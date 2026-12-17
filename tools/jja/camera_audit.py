"""Read-only JJA camera census. See docs/recon/cinematics.md for scope and usage.

Print stable JSON to stdout. --records includes each command, its origin and all
score gates so the editor can trace a count back to its actual execution context.
Never run source commands or assume that every declared line is reachable.
"""
from __future__ import annotations

import argparse
import json
import re
from collections import Counter, defaultdict
from pathlib import Path

from common import BP, REPO, RP
from timelines import tokenize

ASSETS = REPO / "src/main/resources/assets/crb"
# Match terminal verbs only. "camera disabled" in inputpermission is not a shot.
COMMAND = re.compile(
    r"(?:^|\brun\s+)(?P<cmd>camera(?=\s+@)|camerashake|inputpermission|"
    r"titleraw|title|hud|fog|summon(?=\s+gg:impact_)|"
    r"effect(?=\s+@\S+\s+(?:minecraft:)?(?:night_vision|blindness|darkness)\b))\s+", re.I,
)
EMBEDDED = re.compile(r"""["'`](?P<text>[^"'`]*?\b(?:camera\s+@|camerashake\s|inputpermission\s|(?:titleraw|title|hud|fog)\s+@|summon\s+gg:impact_)[^"'`]*)["'`]""", re.I)
GLYPH = re.compile(r"[\ue000-\uf8ff]")
CLIENT_CUES = {"camera_set", "camera_fade", "camera_clear", "shake",
               "impact", "impact_clear", "impact_silhouette", "effect"}


def coord(token: str) -> str:
    if token.startswith("@"):
        return "entity"
    if token.startswith("^"):
        return "local"
    if token.startswith("~"):
        return "relative"
    return "absolute"


def vector(tokens: list[str], key: str) -> str:
    if key not in tokens:
        return "none"
    index = tokens.index(key) + 1
    parts = []
    for t in tokens[index:]:
        if t in {"rot", "facing", "ease", "pos", "default"}:
            break
        parts.append(coord(t))
    return parts[0] if len(set(parts)) == 1 else "mixed"


def classify(path: Path, line: int, text: str) -> dict | None:
    match = COMMAND.search(text)
    if not match:
        return None
    prefix = text[:match.start("cmd")]
    t = tokenize(text[match.start("cmd"):])
    verb = t[0].lower()
    idx = 2 if verb in ("inputpermission", "camerashake") else 1
    target = t[idx]
    row = {"source": path.relative_to(BP).as_posix(), "line": line,
           "command": text, "verb": verb, "target": target,
           "scores": re.findall(r"scores=\{([^}]*)}", text)}
    if verb == "camera":
        row["kind"] = "camera_" + t[2]
        if t[2] == "set":
            row.update(preset=t[3], position=vector(t, "pos"),
                       aim="rotation" if "rot" in t else vector(t, "facing"),
                       eyes="anchored eyes" in prefix,
                       anchors=re.findall(r"\b(?:as|at)\s+(@[aerp](?:\[[^\]]*\])?)", prefix))
            if "ease" in t:
                i = t.index("ease")
                row.update(ease=t[i + 2], seconds=t[i + 1])
        elif t[2] == "fade":
            for key in ("time", "color"):
                i = t.index(key) if key in t else None
                row[key] = " ".join(t[i+1:i+4]) if i is not None else "default"
    elif verb == "camerashake":
        row.update(kind="shake_" + t[1], values=" ".join(t[3:5]),
                   mode=t[5] if len(t) > 5 else "default")
    elif verb == "inputpermission":
        row["kind"] = "_".join(t[3:])
    elif verb in ("title", "titleraw"):
        content = " ".join(t[3:])
        glyphs = [f"{ord(g):04X}" for g in GLYPH.findall(content)]
        row.update(kind="title_" + t[2], glyphs=glyphs)
        if t[2] == "title":
            row["kind"] = "title_glyph" if glyphs else (
                "title_blank" if "§l" in content or "§r" in content else "title_text")
        elif t[2] == "times":
            row["times"] = content
    elif verb == "summon":
        row.update(kind=t[1].lower(), target="world")
    else:
        row["kind"] = verb + "_" + t[2]
    return row


def read_commands(paths: list[Path]):
    for path in paths:
        for n, raw in enumerate(path.read_text(encoding="utf-8-sig").splitlines(), 1):
            line = raw.strip()
            if not line or line.startswith(("#", "//")):
                continue
            texts = ([line.lstrip("/")] if path.suffix == ".mcfunction" else
                     [m.group("text").lstrip("/") for m in EMBEDDED.finditer(line)])
            for text in texts:
                if row := classify(path, n, text):
                    yield row


def coverage() -> dict:
    by_type, presets, glyphs, missing, files = defaultdict(Counter), Counter(), set(), set(), set()
    scripts = sorted((ASSETS / "move_scripts").rglob("*.json"))
    for path in scripts:
        for cue in json.loads(path.read_text(encoding="utf-8"))["cues"]:
            kind = cue["type"]
            if kind not in CLIENT_CUES or (kind == "effect" and cue.get("effect") != "night_vision"):
                continue
            files.add(path)
            audience = cue.get("audience", "self").split(":")[0]
            by_type[kind][audience] += 1
            if kind == "camera_set":
                presets[cue.get("preset", "free")] += 1
            if kind == "impact":
                glyph = cue["glyph"].lower()
                glyphs.add(glyph)
                if not (ASSETS / "textures/glyph" / glyph[:2] / (glyph[2:] + ".png")).is_file():
                    missing.add(glyph)
    return {"scripts": len(scripts), "with_screen_cues": len(files), "by_type": by_type,
            "presets": presets, "unique_glyphs": len(glyphs), "missing_glyphs": sorted(missing)}


def census(records: bool) -> dict:
    functions = sorted((BP / "functions").rglob("*.mcfunction"))
    if not functions or not (RP / "font").is_dir():
        raise SystemExit("Set JJA_ROOT to the directory containing Behaviour/ and Resource/.")
    rows = list(read_commands(functions))
    embedded = list(read_commands(sorted(BP.rglob("*.js")) + sorted(BP.rglob("*.json"))))
    shots = [r for r in rows if r["kind"] == "camera_set"]
    glyphs = {g for r in rows if r["kind"] == "title_glyph" for g in r["glyphs"]}
    report = {
        "functions": len(functions),
        "files_with_camera": len({r["source"] for r in rows if r["verb"] == "camera"}),
        "verbs": Counter(r["verb"] for r in rows),
        "kinds": Counter(r["kind"] for r in rows),
        "targets": {kind: Counter(r["target"][:2] for r in rows if r["kind"] == kind)
                    for kind in ("camera_set", "camera_clear", "camera_fade", "shake_add", "title_glyph")},
        "shots": {key: Counter(r.get(key, "cut") for r in shots)
                  for key in ("preset", "position", "aim", "ease", "seconds")},
        "eyes": sum(r["eyes"] for r in shots),
        "reanchored": sum(bool(r["anchors"]) for r in shots),
        "values": {key: Counter(r[key] for r in rows if key in r)
                   for key in ("time", "color", "mode", "values", "times")},
        "unique_title_glyphs": len(glyphs),
        "title_pages": Counter(g[:2] for g in glyphs),
        "embedded": Counter(r["source"].split("/")[0] + "/" + r["kind"] for r in embedded),
        "generated": coverage(),
    }
    if records:
        report.update(records=rows, embedded_records=embedded)
    return report


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--records", action="store_true", help="include source path, line, gates and full command")
    print(json.dumps(census(parser.parse_args().records), sort_keys=True, ensure_ascii=False, indent=2))
