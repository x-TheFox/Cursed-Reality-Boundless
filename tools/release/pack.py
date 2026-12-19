"""Build an importable Modrinth pack from the tested jar and pinned dependency metadata."""
from hashlib import file_digest
import json
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
PROPS = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines()
             if "=" in line and not line.startswith("#"))


def digest(path, algorithm):
    with path.open("rb") as f:
        return file_digest(f, algorithm).hexdigest()


def verify_familiars(jar):
    """Resolve the same identifiers as the renderer using only the distributed archive."""
    specs = json.loads(jar.read("data/crb/familiars.json"))
    strings = json.loads(jar.read("assets/crb/lang/en_us.json"))
    book = json.loads(jar.read("data/crb/ability_book.json"))
    durations = {v["move"]: v["duration"] for group in book["ten_shadows"] for v in group["variants"]}
    expected = {"rabbitescape", "toad", "white_wolf", "black_wolf", "nue", "serpent",
                "piercingox", "maxelephant", "rounddeer", "mahoragatamed", "agito"}
    if not expected.issubset(specs):
        raise ValueError(f"Missing shikigami: {sorted(expected - specs.keys())}")
    for name, spec in specs.items():
        if not strings.get("entity.crb." + name):
            raise ValueError(f"Missing display name for {name}")
        if not 1 <= spec["counter"] <= durations.get(spec["move"], 0):
            raise ValueError(f"Unreachable summon frame for {name}")
        art = {}
        for field in ("model", "texture", "file"):
            ns, path = spec[field].split(":", 1)
            art[field] = jar.read(f"assets/{ns}/{path}")
        if not art["texture"].startswith(b"\x89PNG\r\n\x1a\n"):
            raise ValueError(f"Invalid PNG for {name}")
        if not json.loads(art["model"])["minecraft:geometry"]:
            raise ValueError(f"Empty geometry for {name}")
        clips = json.loads(art["file"])["animations"]
        if spec["walk"] not in clips or (spec["idle"] and spec["idle"] not in clips):
            raise ValueError(f"Missing animation for {name}")
    return len(specs)


def verify_encounters(jar):
    """Ensure the installer contains the target mobs, their art and the playable phone pool."""
    mobs = json.loads(jar.read("data/crb/curses.json"))
    quests = json.loads(jar.read("data/crb/missions.json"))
    items = json.loads(jar.read("data/crb/items.json"))
    if not {"phone", "stats_book"}.issubset(items):
        raise ValueError("Missing progression items")
    natural = set()
    for group in ("beach", "monster", "soulsand_valley"):
        data = json.loads(jar.read(f"data/crb/neoforge/biome_modifier/curses_{group}.json"))
        natural.update(row["type"] for row in data["spawners"])
    if len(mobs) < 25 or len(natural) < 22 or natural != {"crb:" + k for k, v in mobs.items() if v.get("spawn")}:
        raise ValueError("Missing ordinary curses or mismatched spawn tables")
    for name, spec in mobs.items():
        for asset in [spec["model"], *spec["textures"], spec["animation"]]:
            if asset:
                ns, path = asset.split(":", 1)
                if not jar.getinfo(f"assets/{ns}/{path}").file_size:
                    raise ValueError(f"Empty resource for {name}")
    people = json.loads(jar.read("data/crb/sorcerers.json"))
    spawners = json.loads(jar.read("data/crb/neoforge/biome_modifier/sorcerers.json"))["spawners"]
    if len(people) != 7 or len(spawners) != 5 or {row["type"] for row in spawners} != {
            "crb:" + name for name, spec in people.items() if spec.get("spawn")}:
        raise ValueError("Mismatched sorcerer spawn table")
    for name, spec in people.items():
        for layer in spec["layers"]:
            if not layer["textures"]:
                raise ValueError(f"Empty texture list for {name}")
            for asset in [layer["model"], *layer["textures"]]:
                ns, path = asset.split(":", 1)
                if not jar.getinfo(f"assets/{ns}/{path}").file_size:
                    raise ValueError(f"Empty resource for {name}")
    offered = {tag for side in ("rolls", "watcher") for pool in quests[side].values() for tag in pool}
    grades = {
        "curse": {str(v["credit"]) for v in mobs.values() if v.get("spawn")},
        "sorcerer": {str(g) for v in people.values() if v.get("spawn") for g in v["credits"]},
        "villager": {"0"},
    }
    if len(offered) < 17 or offered != quests["hunts"].keys():
        raise ValueError("Missing or unreachable phone hunts")
    for tag in offered:
        hunt = quests["hunts"][tag]
        if not grades[hunt["kind"]].intersection(hunt["ranges"]):
            raise ValueError(f"No natural targets for {tag}")
    print(f"Verified {len(mobs)} ordinary curses, {len(natural)} natural curse spawns, {len(people)} sorcerer types and {len(offered)} phone hunts")


def main():
    version = PROPS["mod_version"]
    jar = ROOT / "build/libs" / f"crb-{version}.jar"
    pack = jar.with_suffix(".mrpack")
    with ZipFile(jar) as z:
        assert z.testzip() is None
        print(f"Verified {verify_familiars(z)} shikigami in {jar.name}")
        verify_encounters(z)
        assert version in z.read("META-INF/neoforge.mods.toml").decode()
        for name in ("items", "domains", "ability_book"):
            assert json.loads(z.read(f"data/crb/{name}.json"))
    files = json.loads((HERE / "dependencies.json").read_text())
    assert all(f["downloads"][0].startswith("https://cdn.modrinth.com/") for f in files)
    release = f"https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/download/v{version}"
    files.append(dict(path="mods/" + jar.name, env={"client": "required", "server": "required"},
                      hashes={k: digest(jar, k) for k in ("sha1", "sha512")},
                      fileSize=jar.stat().st_size, downloads=[release + "/" + jar.name]))
    manifest = dict(game="minecraft", formatVersion=1, versionId=version, name=PROPS["mod_name"],
                    dependencies={"minecraft": PROPS["minecraft_version"], "neoforge": PROPS["neo_version"]},
                    files=files)
    with ZipFile(pack, "w", ZIP_DEFLATED) as z:
        z.writestr("modrinth.index.json", json.dumps(manifest, indent=2))
    with ZipFile(pack) as z:
        assert json.loads(z.read("modrinth.index.json")) == manifest
    (jar.parent / "SHA256SUMS").write_text("".join(digest(p, "sha256") + "  " + p.name + "\n" for p in (jar, pack)))
    print(jar.name, pack.name)


if __name__ == "__main__":
    main()
