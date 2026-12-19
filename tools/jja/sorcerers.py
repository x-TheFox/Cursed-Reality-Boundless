"""Bind the ordinary and abnormal BP sorcerers to their layered RP controllers."""
import json
import math
from common import BP, RP, files, load_json
from curses import ART, DATA, MODIFIERS, BIOMES, read_rule


def convert():
    client = load_json(ART / "jja/entities.json")
    strings = load_json(ART / "lang/en_us.json")
    rules = {}
    for path in files(BP / "spawn_rules", ".json"):
        rule = read_rule(path)
        key = rule["description"]["identifier"]
        if "sorcerer" in key:
            rules[key] = (path, rule["conditions"][0])
    records = {}
    spawners = []
    for path in sorted((BP / "entities").glob("*sorcerer*.json")):
        entity = load_json(path)["minecraft:entity"]
        source = entity["description"]["identifier"]
        if not source.startswith(("ds:sorcerer_male", "ds:sorcerer_female", "ds:faceless_sorcerer")):
            continue
        key = source.split(":")[1]
        assert strings.get("entity.crb." + key)
        art = client[source]
        geo = art["geometry"]
        textures = art["textures"]
        layers = []
        controls = load_json(RP / f"entity/entities/{key}.json")["minecraft:client_entity"]["description"]["render_controllers"]

        def layer(name, prefix):
            variants = [v for k, v in textures.items() if k.startswith(prefix)]
            if not variants and key == "faceless_sorcerer" and name == "eyes":
                return
            assert variants and all((ART / name[4:]).is_file() for name in [geo[name], *variants]), (key, name)
            layers.append(dict(model=geo[name], textures=variants))

        layer("skin", "skincolour_")
        layer("eyes", "eyes_")
        if "controller.render.eyelashes" in controls:
            layer("eyes", "eyelashes")
        costume = "outfitfemale_sorcerer" if "controller.render.outfitfemale" in controls else "outfitmale_sorcerer"
        layer(costume, costume)
        if "controller.render.belt" in controls:
            layer("belt", "belt")
        layer("hair_female" if "controller.render.hair_female" in controls else "hair", "hair_")
        comp = entity["components"]
        hp = comp["minecraft:health"]
        box = comp["minecraft:collision_box"]
        targeting = comp["minecraft:behavior.nearest_attackable_target"]
        grade, = [int(v[5:]) for v in comp["minecraft:type_family"]["family"] if v.startswith("grade")]
        death = entity["events"]["mob_die"]["queue_command"]["command"][0].removeprefix("function ")
        abnormal = key == "faceless_sorcerer"
        credits = [] if abnormal else [3, 4] if grade == 4 else [grade]
        row = dict(source=path.relative_to(BP).as_posix(), death=death, grade=grade, credits=credits, abnormal=abnormal,
                   hp=min(hp["value"], hp["max"]), maxHp=hp["max"], damage=comp["minecraft:attack"]["damage"],
                   speed=comp["minecraft:movement"]["value"], radius=targeting["within_radius"],
                   mustSee=targeting["must_see"], scale=comp["minecraft:scale"]["value"],
                   width=box["width"], height=box["height"], layers=layers)
        if source in rules:
            spawn, rule = rules[source]
            assert rule["minecraft:biome_filter"]["value"] == "monster"
            weight = rule["minecraft:weight"]["default"]
            light = rule["minecraft:brightness_filter"]
            herd = rule.get("minecraft:herd", {})
            row["spawn"] = dict(source=spawn.relative_to(BP).as_posix(), weight=weight, underground=False,
                                minLight=light["min"], maxLight=light["max"])
            spawners.append(dict(type="crb:" + key, weight=math.ceil(weight), minCount=herd.get("min_size", 1),
                                 maxCount=herd.get("max_size", 1)))
        records[key] = row
    assert len(records) == 7 and len(spawners) == 5
    MODIFIERS.mkdir(parents=True, exist_ok=True)
    modifier = dict(type="neoforge:add_spawns", biomes=BIOMES["monster"], spawners=spawners)
    (MODIFIERS / "sorcerers.json").write_text(json.dumps(modifier, indent=2) + "\n")
    (DATA / "sorcerers.json").write_text(json.dumps(records, indent=2) + "\n")


if __name__ == "__main__":
    convert()
