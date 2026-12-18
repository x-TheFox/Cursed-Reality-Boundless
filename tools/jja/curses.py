"""Compile the Modulo curse death rewards, native entity definitions and spawn data."""
import json
import math
import re
from pathlib import Path
from common import BP, REPO, files, load_json

ROOT = REPO / "src/main/resources"
ART = ROOT / "assets/crb"
DATA = ROOT / "data/crb"
MODIFIERS = DATA / "neoforge/biome_modifier"
BIOMES = {"monster": "#minecraft:is_overworld", "beach": "#minecraft:is_beach",
          "soulsand_valley": "minecraft:soul_sand_valley"}


def read_rule(path):
    # These two Modulo files omit the comma before adjust_for_weather.
    if path.name in ("centipede_curse.json", "azureflames_curse.json"):
        source = path.read_text(encoding="utf-8-sig")
        source, n = re.subn(r'("max"\s*:\s*15)(\s*"adjust_for_weather")', r'\1,\2', source)
        assert n == 1, path
        data = json.loads(source)
    else:
        data = load_json(path)
    return data["minecraft:spawn_rules"]


def compile_curses():
    client = json.loads((ART / "jja/entities.json").read_text())
    strings = json.loads((ART / "lang/en_us.json").read_text())
    rules = {}
    for path in files(BP / "spawn_rules", ".json"):
        rule = read_rule(path)
        rules[rule["description"]["identifier"]] = (rule, path)
    result = {}
    groups = {key: [] for key in BIOMES}
    for path in files(BP / "entities/curses", ".json"):
        entity = load_json(path)["minecraft:entity"]
        source = entity["description"]["identifier"]
        components = entity["components"]
        events = json.dumps(entity.get("events", {}))
        # Ordinary curses carry a direct XP selector. Boss deaths dispatch separate functions.
        reward = re.search(r'scoreboard players (?:random|add) @p\[r=(\d+)(,tag=!lonewolf)?\] expadd (\d+)(?: (\d+))?', events)
        if not reward or not source.startswith("ds:"):
            continue
        key = source[3:]
        death, = [v["queue_command"]["command"] for v in entity["events"].values() if " expadd " in str(v)]
        sound, = [cmd.split() for cmd in death if cmd.startswith("playsound ")]
        particles = []
        for cmd in death:
            if cmd.startswith("particle "):
                _, name, *pos = cmd.split()
                y = "".join(pos).split("~")[2] if pos else ""
                particles.append(dict(name=name, y=float(y or 0)))
        radius, lone, low, high = reward.groups()
        credit = re.search(r'function missions/credit/killcredit_grade(\d)curse', events)
        assert credit and strings.get("entity.crb." + key), source
        art = client[source]
        model = art["geometry"]["default"]
        textures = [v for k, v in art["textures"].items() if k.startswith("mushroom_curse")] or [art["textures"]["default"]]
        assert all((ART / v[4:]).is_file() for v in [model, *textures]), key
        anims = art["animations"]
        clips = {k: anims[k] for k in ("move", "static", "sprint", "bob") if 'file' in anims.get(k, {})}
        anim = next(iter(clips.values()))["file"] if clips else ""
        def clip(name):
            rec = clips.get(name)
            if not rec:
                return ""
            assert rec["file"] == anim and rec["animation"] in load_json(ART / anim[4:])["animations"], key
            return rec["animation"]

        def component(name, default=None):
            return components.get("minecraft:" + name, default)

        stats = component("behavior.nearest_attackable_target")
        box = component("collision_box")
        attack = component("attack")
        melee = component("behavior.melee_attack", {})
        flying = not component("physics", {}).get("has_gravity", True)
        grade, = [int(v[5:]) for v in component("type_family")["family"] if re.fullmatch(r"grade\d", v)]
        spec = dict(source=path.relative_to(BP).as_posix(), hp=component("health")["max"],
                    speed=component("movement")["value"], damage=attack["damage"],
                    follow=component("follow_range"), radius=stats["within_radius"],
                    mustSee=stats["must_see"], multiplier=melee.get("speed_multiplier", 1),
                    deathSound=sound[1], pitch=float(sound[5]), particles=particles,
                    grade=grade, credit=int(credit[1]), effect=attack.get("effect_name", ""),
                    effectTicks=round(attack.get("effect_duration", 0) * 20),
                    flying=flying, scale=component("scale", {}).get("value", 1),
                    width=box["width"], height=box["height"], model=model, textures=textures, animation=anim,
                    idle=clip("static") or clip("bob"), walk=clip("move"), sprint=clip("sprint"),
                    minXp=int(low), maxXp=int(high or low), xpRange=int(radius), excludesLoneWolf=bool(lone))
        if source in rules:
            rule, spawn_path = rules[source]
            condition, = rule["conditions"]
            biome = condition["minecraft:biome_filter"]["value"]
            light = condition["minecraft:brightness_filter"]
            herd = condition.get("minecraft:herd", {})
            weight = condition["minecraft:weight"]["default"]
            spec["spawn"] = dict(source=spawn_path.relative_to(BP).as_posix(), weight=weight,
                                 underground="minecraft:spawns_underground" in condition,
                                 minLight=light["min"], maxLight=light["max"])
            groups[biome].append(dict(type="crb:" + key, weight=math.ceil(weight),
                                      minCount=herd.get("min_size", 1), maxCount=herd.get("max_size", 1)))
        result[key] = spec
    assert len(result) == 25 and sum(map(len, groups.values())) == 22
    MODIFIERS.mkdir(parents=True, exist_ok=True)
    for key, spawners in groups.items():
        modifier = dict(type="neoforge:add_spawns", biomes=BIOMES[key], spawners=spawners)
        (MODIFIERS / ("curses_" + key + ".json")).write_text(json.dumps(modifier, indent=2) + "\n")
    (DATA / "curses.json").write_text(json.dumps(result, indent=2) + "\n")


if __name__ == "__main__":
    compile_curses()
