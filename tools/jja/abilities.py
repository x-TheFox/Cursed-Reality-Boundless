"""Compile the 1.82 click → form → driver table into the shared Java ability book.

Run after convert.py and timelines.py. The source selectors are read as data,
never executed. Reject unmapped actions so new variants cannot disappear silently.
"""
from __future__ import annotations

import collections
import json
import re
from pathlib import Path

from common import BP, REPO, files, load_json, load_lang, strip_fmt, try_load

FUNCTIONS = BP / "functions"
DATA = REPO / "src/main/resources/data/crb"
ASSETS = REPO / "src/main/resources/assets/crb"
PROGRESS = REPO / "docs/progress"
TECHNIQUES = {
    "absorption": "absorption", "boogie_woogie": "boogie_woogie", "delusional": "delusional",
    "explosive": "explosive", "flames": "disaster_flames", "hr": "heavenly_restriction",
    "idle_transfig": "idle_transfiguration", "judgeman": "judgeman", "kashimo": "mythical_beast_amber",
    "light": "light", "limitless": "limitless", "lovetrain": "love_train", "shikigami": "ten_shadows",
    "speech": "cursed_speech", "sukuna": "shrine", "yuji": "soul_shrine", "small_cts": "pain_killer"
}
# These helpers latch an input or report a failed condition. They aren't casts.
MARKERS = {"back", "cannot", "lovetrainclick", "lovetrainclickfist"}
# Keep the previous Limitless exclusions.
SKIP = {"jfk", "glocks"}
CLICK = re.compile(r"(?:^|run )tag @s(?:\[.*?\])?\s+add (\w+)\s*$")
SCORE = re.compile(r"players (set|add|remove) @s(?:\[.+?\])?\s+(\w+)\s+(\d+)")
CONDITION = re.compile(r"\b(strength|agility|endurance|finger|health_percent|body_transformation|"
                       r"transfigured_human_count|absorption|blackflashlearn|painkiller)=([.\d]+)")
CLOCKS = {"move", "cutscene", "sukunacutscene", "domainstart"}
LIMITLESS_NAMES = {
    "limitless1": "Infinity",
    "limitless1b": "Infinite Pressure",
    "limitless1c": "Infinity: Levitation",
    "limitless2": "Lapse Blue",
    "limitless2b": "Maximum Output: Blue",
    "limitless2c": "Lapse Blue",
    "limitless2e": "Enchanted Lapse Blue",
    "limitless3": "Reversal Red",
    "limitless3b": "Reversal Red",
    "limitless3c": "Maximum Output: Red",
    "limitless3e": "Enchanted Reversal Red",
    "limitless4": "Spatial Blitz",
    "limitless4b": "Spatial Burst",
    "limitless4c": "Spatial Warp",
    "limitless5": "Hollow Purple",
    "limitless5b": "Hollow Purple: Incantation",
    "limitless5c": "200% Hollow Purple",
    "limitless5d": "Hollow Purple: Limitless"
}
NAMED_DOMAINS = {
    "limitless": "Unlimited Void", "flames": "Coffin of the Iron Mountain",
    "yuji": "Soul Shrine", "sukuna": "Malevolent Shrine", "lovetrain": "Idle Death Gamble",
    "shikigami": "Chimera Shadow Garden", "idle_transfig": "Self-Embodiment of Perfection"
}
BRANCH_NAMES = {
    "sukunadomain2": "Malevolent Kitchen", "sukunadomain3": "Incomplete Shrine",
    "heian_awakening": "Heian Awakening", "ask_brother": "Ask Brother",
    "beastawakening": "Mythical Beast Amber", "fuga_use": "Divine Flames",
}
LANG = load_lang()


def field(pattern, line, default=""):
    match = re.search(pattern, line)
    return match[1] if match else default


def read(path):
    return ["" if line.lstrip().startswith("#") else line.strip()
            for line in path.read_text(encoding="utf-8-sig", errors="replace").splitlines()]


def tags(line):
    return re.findall(r"\btag=(!?\w+)", line)


def index_drivers(folder):
    by_tag = collections.defaultdict(list)
    for path in sorted((FUNCTIONS / folder).rglob("*.mcfunction")):
        if not (path.stem.endswith(("_moves", "_attacks")) or
                path.stem in {"painkiller", "cutscenes", "idle_transfig", "lovetrain"}):
            continue
        for line in read(path):
            dest = field(r"run function ([\w/]+)", line)
            if dest:
                for tag in tags(line):
                    if not tag.startswith("!"):
                        by_tag[tag].append((dest, line))
    return by_tag


def resolve(drivers, form, selector, item, clock):
    candidates = []
    for path, driver in drivers[form]:
        required = field(r"item=ds:(\w+)", driver) or field(r"tag=(gavel\d)", driver)
        if required and required != item:
            continue
        if any((tag[1:] if tag.startswith("!") else "!" + tag) in tags(selector) for tag in tags(driver)):
            continue
        if re.search(r"scores=\{", driver) and clock + "=" not in driver:
            continue
        candidates.append(path)
    # The old Mahito route and its replacement share the same marker.
    if candidates == ["idle_transfig/idle1", "idle_transfig/soul_ab2"]:
        return candidates[-1]
    if len(candidates) != 1:
        raise ValueError(f"{item}/{form}/{clock} matched {candidates}")
    return candidates[0]


def display_name(block, folder, item, form, domain, item_names):
    if form in BRANCH_NAMES:
        return BRANCH_NAMES[form]
    if domain and folder in NAMED_DOMAINS:
        return NAMED_DOMAINS[folder]
    for kind, key in re.findall(r'"(translate|text)"\s*:\s*"([^"]+)"', block):
        line = strip_fmt(LANG.get(key, "") if kind == "translate" else key).strip()
        match = re.match(r"(.+?)\s+(?:is|are) (?:on|in) cooldown", line, re.I)
        if match:
            return match[1].removeprefix("This ").replace("Dont Move", "Don't Move")
    return item_names.get(item) or item.replace("_", " ").title()


def title_index():
    result = {}
    for path in files(BP / "items", ".json"):
        obj = (try_load(path) or {}).get("minecraft:item", {})
        item = obj.get("description", {}).get("identifier", "").split(":")[-1]
        desc = obj.get("components", {}).get("minecraft:display_name", {})
        title = desc.get("value", "") if isinstance(desc, dict) else desc
        title = strip_fmt(LANG.get(title, title)).strip().split("\n")[0].strip()
        if title:
            result[item] = title
    return result


def modifiers(line):
    def score(key):
        return {"0": "0", "1": "1"}.get(field(r"\b" + key + "=(\\d)", line), "-")
    def tag(key):
        return "1" if key in flags else "0" if "!" + key in flags else "-"
    flags = tags(line)
    jump = score("detect_jump")
    # 1.82 checks air beneath the feet separately from a held jump key.
    # Use the airborne gesture for falling and the down-look branch as well.
    if re.search(r"\bif block ~~-\S+~ air", line):
        jump = "1"
    elif "unless block" in line and "~ air" in line:
        jump = "0"
    sprint = score("detect_sprint")
    if sprint == "-":
        sprint = score("sprinting")
    down = {"0": "1", "1": "0", "-": "-"}[tag("uplook")]
    held = "-"
    if "item=ds:sukuna1," in line and jump == "1":
        held = score("detect_jump")
    return "".join([score("Sneaking"), jump, down, tag("lookingup"), sprint, tag("back"), held])


def gates(line):
    values = []
    for t in tags(line):
        if t.endswith(("click", "clickfist")) or t in {
                "itemUse", "uplook", "!uplook", "lookingup", "!lookingup", "!back", "back"}:
            continue
        values.append(t)
    for key, test in CONDITION.findall(line):
        # Pain Killer uses an "unless entity @s" range before the success tag.
        negate = "!" if "unless entity @s[scores={" + key + "=" in line else ""
        values.append(negate + key + "=" + test)
    return list(dict.fromkeys(values))


def branches(path, drivers, titles, durations):
    lines = read(path)
    src = str(path.relative_to(FUNCTIONS).with_suffix(""))
    folder = src.split("/")[0]
    starts = [(i, m[1]) for i, line in enumerate(lines) if (m := CLICK.search(line))]
    for ix, (i, tag) in enumerate(starts):
        if tag in SKIP or tag in MARKERS:
            continue
        line = lines[i]
        item = field(r"tag=itemUse:ds:(\w+)", line) or field(r"item=ds:(\w+)", line)
        stop = starts[ix+1][0] if ix+1 < len(starts) else len(lines)
        block = "\n".join(lines[i:stop])
        scores = SCORE.findall(block)
        times = [(key, int(value)) for op, key, value in scores if op != "remove" and key in CLOCKS]
        if not item or not times:
            raise ValueError(f"Missing item or counter in {src}:{i+1} {tag}")
        clock, duration = times[0]
        cd, ticks = next(((key, int(value)) for op, key, value in scores
                          if op != "remove" and re.fullmatch(r"ability\d+|wep\d+|sukuna_ab\d+|domainCD", key)), (tag, 0))
        cost = next((int(v) for op, key, v in scores if op == "remove" and key == "Energy"), 0)
        threshold = int(field(r"\bEnergy=(\d+)", line, str(cost)))
        move = resolve(drivers, tag, line, item, clock)
        if durations is not None and "crb:" + move not in durations:
            raise ValueError(f"No timeline for {move}")
        if durations is not None and durations["crb:" + move] != duration:
            raise ValueError(f"Stale duration for {move}, regenerate timelines first")
        domain = cd == "domainCD" or clock == "domainstart"
        name = display_name(block, folder, item, tag, domain, titles)
        if folder == "limitless":
            name = LIMITLESS_NAMES.get(move.split("/")[-1], name)
        yield item, domain, dict(source=f"{src}:{i+1}", form=tag, name=name, move=move, clock=clock,
                                 duration=duration, cost=cost, threshold=threshold, cooldown=cd, ticks=ticks,
                                 input=modifiers(line), gates=gates(line))


def input_paths(folder):
    for path in sorted((FUNCTIONS / folder).glob("*.mcfunction")):
        if path.stem.endswith("_click") or path.stem in {
                "use_attack", "painkiller_use", "hr_clickfist", "lovetrain_clickfist", "lovetrain_clicks", "gavel_clicks"}:
            yield path


def known_starts():
    """Used by timelines.py before the generated resource index exists."""
    result = {}
    for folder in TECHNIQUES:
        drivers = index_drivers(folder)
        for path in input_paths(folder):
            for _, _, row in branches(path, drivers, {}, None):
                result[row["move"]] = row["duration"]
    return result


def build():
    titles = title_index()
    durations = load_json(DATA / "move_durations.json")
    groups = {}
    for folder, technique in TECHNIQUES.items():
        drivers = index_drivers(folder)
        index = {}
        for path in input_paths(folder):
            for item, domain, row in branches(path, drivers, titles, durations):
                model = ASSETS / f"models/item/{item}.json"
                texture = load_json(model)["textures"]["layer0"].split(":")[-1]
                unlock = int(field(r"(\d+)$", item, "1"))
                if "combat" in item or item.startswith("gavel") or item == "speech4":
                    unlock = 1
                if item == "heian_transformation":
                    unlock = 6
                if item == "delusional2":
                    unlock = 1
                entry = index.setdefault(item, dict(item=item, icon=texture, unlock=unlock, domain=domain, variants=[]))
                if entry["domain"] != domain:
                    raise ValueError(f"Mixed domain and ordinary keys for {item}")
                entry["variants"].append(row)
        groups[technique] = sorted(index.values(), key=lambda e: ("combat" in e["item"] or
                                 "fists" in e["item"] or e["item"].startswith("gavel"), e["unlock"]))
    return groups


def write(book):
    (DATA / "ability_book.json").write_text(json.dumps(book, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    lang_path = ASSETS / "lang/en_us.json"
    lang = {key: val for key, val in load_json(lang_path).items() if not key.startswith("ability.crb.pack.")}
    for key, group in book.items():
        lang.setdefault("technique.crb." + key, key.replace("_", " ").title())
        for page in group:
            for row in page["variants"]:
                lang["ability.crb.pack." + row["move"].replace("/", ".")] = row["name"]
    lang_path.write_text(json.dumps(lang, ensure_ascii=False, sort_keys=True, indent=1) + "\n", encoding="utf-8")
    rows = ["# Click and stance coverage", "", "Generated with `tools/jja/abilities.py` from JJA 1.82. "
            "Each entry has a dispatcher and a compiled countdown. Runtime tests are tracked separately in [the ledger](PARITY.md).",
            "", "The seven input columns encode crouch, airborne, down, up, sprint, backward movement and holding jump. "
            "1 means required, 0 means excluded and a dash accepts either. CE shows required and spent. "
            "CD and duration use 20 ticks per second.", ""]
    count = 0
    for key, group in book.items():
        rows += ["## " + key.replace("_", " ").title(), "", "| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |",
                 "|---|---|---|---|---|---|---|---|---|"]
        for page in group:
            for row in page["variants"]:
                count += 1
                rows.append("| " + " | ".join([page["item"], row["name"], "`" + row["input"] + "`",
                            f"{row['threshold']} / {row['cost']}", str(row["ticks"]), str(row["duration"]),
                            ", ".join(row["gates"]), row["source"], row["move"]]) + " |")
        rows.append("")
    PROGRESS.mkdir(exist_ok=True, parents=True)
    (PROGRESS / "abilities.md").write_text("\n".join(rows), encoding="utf-8")
    print(f"Compiled {count} branches in {sum(map(len, book.values()))} groups for {len(book)} techniques")


if __name__ == "__main__":
    write(build())
