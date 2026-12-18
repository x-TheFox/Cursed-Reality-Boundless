"""Resolve Modulo familiar_entity transformations into native Java mob definitions."""
import json
import re
from common import BP, REPO, files, try_load

ROOT = REPO / "src/main/resources"
ART = ROOT / "assets/crb"
DATA = ROOT / "data/crb"
# Input, helper or charge, direct summon(s). The attack overrides below come
# from the helper MCFunctions rather than a zero or missing minecraft:attack.
ROUTES = {
    1: ("rabbit_spawn", "rabbitescape"),
    2: ("toad_spawn", "toad"),
    3: ("dog_spawn", "white_wolf", "black_wolf"),
    4: ("summon ds:nue", "nue"),
    5: ("serpent_spawn", "serpent"),
    6: ("summon ds:oxrush", "piercingox"),
    7: ("elephant_spawn", "maxelephant"),
    8: ("deer_spawn", "rounddeer"),
    10: ("mahoraga_spawn", "mahoragatamed"),
    11: ("agito_spawn", "agito"),
}


def fn(name):
    return (BP / "functions/shikigami" / (name + ".mcfunction")).read_text(encoding="utf-8-sig")


def compile_familiars():
    client = json.loads((ART / "jja/entities.json").read_text())
    server = {}
    for path in files(BP / "entities", ".json"):
        obj = (try_load(path) or {}).get("minecraft:entity", {})
        if "description" in obj:
            server[obj["description"]["identifier"]] = obj
    life = dict(re.findall(r"@s\[type=ds:(\w+)\] Deleter (\d+)", fn("shikigami_spawn")))
    rabbits = server["minecraft:player"]["component_groups"]["ds:rabbitescape_spawn"]
    count = rabbits["minecraft:spawn_entity"]["entities"]["num_to_spawn"]
    direct = {"nue": ("nue", "animation.nue.sweep"), "piercingox": ("bull", "animation.ox.charge"),
              "toad": ("toad", "animation.toad.tounge1")}
    result = {}
    for slot, (helper, *ids) in ROUTES.items():
        move = "shikigami" + str(slot)
        source = fn(move)
        command = "run " + (helper if helper.startswith("summon ") else "function shikigami/shikigami/" + helper)
        handoff, = [line for line in source.splitlines() if command in line and not line.startswith("#")]
        counter = int(re.search(r"move=(\d+)", handoff)[1])
        for key in ids:
            entity = client["ds:" + key]
            info = server["ds:" + key]["components"]
            box = info["minecraft:collision_box"]
            stats = info.get("minecraft:behavior.nearest_attackable_target", {})
            attack = info.get("minecraft:attack", {}).get("damage", 0)
            # nue_sweep, shikigami/{ox_rush,maxelephant,mahoraga/m1s,agito/m1s}.
            attack = {"nue": 8, "piercingox": 20, "maxelephant": 10, "mahoragatamed": 5, "agito": 2}.get(key, attack)
            if key in direct:
                file, walk = direct[key]
                file = f"crb:animations/{file}.animation.json"
                idle = ""
            else:
                anim = entity["animations"]["move"]
                walk, file = anim["animation"], anim["file"]
                idle = entity["animations"].get("static", {}).get("animation", "")
            if key in ("piercingox", "nue"):
                life[key] = re.search(r"Deleter (\d+)", source)[1]
            tex = entity["textures"]
            model = entity["geometry"]["default"]
            texture = tex.get("default", tex.get("black"))
            assert all((ART / path[4:]).is_file() for path in [file, texture, model]), key
            anims = json.loads((ART / file[4:]).read_text())["animations"]
            assert walk in anims and (not idle or idle in anims), key
            result[key] = dict(move="shikigami/" + move, counter=counter, count=count if slot == 1 else 1,
                               lifetime=int(life[key]), hp=info["minecraft:health"]["max"],
                               speed=info.get("minecraft:movement", {}).get("value", 0),
                               multiplier=info.get("minecraft:behavior.melee_attack", {}).get("speed_multiplier", 1),
                               radius=stats.get("within_radius", 0), follow=info.get("minecraft:follow_range", 0),
                               damage=attack, scale=info.get("minecraft:scale", {}).get("value", 1),
                               width=box["width"], height=box["height"], model=model, texture=texture,
                               file=file, idle=idle, walk=walk)
    strings = json.loads((ART / "lang/en_us.json").read_text())
    assert all(strings["entity.crb." + key] for key in result)
    (DATA / "familiars.json").write_text(json.dumps(result, indent=2) + "\n")


if __name__ == "__main__":
    compile_familiars()
