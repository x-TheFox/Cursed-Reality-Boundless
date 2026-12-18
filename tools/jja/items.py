"""Compile inventory metadata after convert.py and abilities.py, without rewriting other translations."""
import json
import subprocess
from pathlib import Path
from abilities import ASSETS, BP, DATA, LANG, files, strip_fmt, title_index, try_load


def compile_catalog():
    names = title_index()
    items = {}
    for path in files(BP / "items", ".json"):
        obj = (try_load(path) or {}).get("minecraft:item", {})
        if not obj:
            continue
        key = obj["description"]["identifier"].split(":")[-1]
        props = obj["components"]
        wear = props.get("minecraft:wearable", {})
        label = props["minecraft:display_name"]
        text = label["value"] if isinstance(label, dict) else label
        info = strip_fmt(LANG.get(text, text)).strip().splitlines()[1:]
        assert (ASSETS / f"models/item/{key}.json").is_file(), key
        assert key not in items, key
        items[key] = dict(stack=props["minecraft:max_stack_size"],
                          durability=props.get("minecraft:durability", {}).get("max_durability", 0),
                          damage=props.get("minecraft:damage", 0),
                          slot=wear.get("slot", "").removeprefix("slot.armor."),
                          armor=wear.get("protection", 0), foil=bool(props.get("minecraft:foil")),
                          notes=[line.strip() for line in info if line.strip()])
    for path in (DATA / "crb_kits").glob("*.json"):
        for item in json.loads(path.read_text()).get("items", []):
            assert item["id"][4:] in items, item
    # JJA uses textures/items (plural). The vanilla atlas scans textures/item.
    # Declare only our sprites, leaving the other mods' resource directories alone.
    sprites = {json.loads((ASSETS / f"models/item/{k}.json").read_text())["textures"]["layer0"]
               for k in items}
    for sprite in sprites:
        assert sprite.startswith("crb:") and (ASSETS / "textures" / (sprite[4:] + ".png")).is_file(), sprite
    atlas = ASSETS.parent / "minecraft/atlases/blocks.json"
    atlas.parent.mkdir(parents=True, exist_ok=True)
    sizes = subprocess.run(["java", "-Djava.awt.headless=true", str(Path(__file__).with_name("AtlasIcons.java")),
                            str(ASSETS / "textures"), *(name[4:] for name in sorted(sprites))],
                           check=True, text=True, capture_output=True)
    copied = set(sizes.stdout.splitlines())
    sources = []
    for name in sorted(sprites):
        entry = {"type": "minecraft:single", "resource": name}
        if name[4:] in copied:
            entry.update(resource="crb:atlas/" + name[4:], sprite=name)
        sources.append(entry)
    atlas.write_text(json.dumps({"sources": sources}, indent=2) + "\n")
    lang = ASSETS / "lang/en_us.json"
    strings = json.loads(lang.read_text())
    strings.update({"item.crb." + k: names[k] for k in items})
    strings["itemGroup.crb"] = "Cursed Reality"
    (DATA / "items.json").write_text(json.dumps(items, indent=2, sort_keys=True, ensure_ascii=False) + "\n")
    lang.write_text(json.dumps(strings, indent=1, sort_keys=True, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    compile_catalog()
