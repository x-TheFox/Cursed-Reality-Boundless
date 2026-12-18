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


def main():
    version = PROPS["mod_version"]
    jar = ROOT / "build/libs" / f"crb-{version}.jar"
    pack = jar.with_suffix(".mrpack")
    with ZipFile(jar) as z:
        assert z.testzip() is None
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
