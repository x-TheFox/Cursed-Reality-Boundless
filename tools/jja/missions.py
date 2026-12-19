"""Extract ordinary hunt pools, eligibility ranges and completion rewards for both factions."""
import json
import re

from common import BP, REPO

BASE = BP / "functions/missions"


def script(path):
    return (BASE / (path + ".mcfunction")).read_text(encoding="utf-8-sig")


def hunts(kind):
    result = {}
    for grade in range(1, 5):
        credit = script(f"credit/killcredit_grade{grade}{kind}")
        matches = re.findall(rf"if entity @p\[tag=(killquest_\d+{kind}s?_\w+grade),r=(\d+)\]", credit)
        for tag, radius in matches:
            rule = re.search(tag + r",scores=\{mission_credit=(\d+)\.\.\}\] at @s run function missions/rewards/(\w+)", credit)
            assert rule, tag
            amount, reward = rule.groups()
            path = "rewards/" + reward
            xp, = re.findall(r"scoreboard players add @s expadd (\d+)", script(path))
            data = result.setdefault(tag, dict(target=int(amount), source="functions/missions/" + path + ".mcfunction",
                                                kind=kind, xp=int(xp), ranges={}))
            assert data["target"] == int(amount) and data["xp"] == int(xp)
            data["ranges"][grade] = int(radius)
    assert len(result) == 9
    return result


def villagers():
    credit = script("credit/killcredit_villager")
    # The radius is on the caller in mobs/villager_death, not the credit function.
    radius, = re.findall(r"@a\[tag=curse,r=(\d+),m=!spectator\] at @s run function missions/credit/killcredit_villager",
                         script("../mobs/villager_death"))
    result = {}
    for count in (5, 10):
        tag = f"killquest_{count}villagers"
        path = f"rewards/{count}villagers"
        assert tag in credit and f"mission_credit={count}.." in credit and path in credit
        xp, = re.findall(r"scoreboard players add @s expadd (\d+)", script(path))
        result[tag] = dict(target=count, source="functions/missions/" + path + ".mcfunction",
                           kind="villager", xp=int(xp), ranges={0: int(radius)})
    return result


def interval(value, ceiling):
    low, sep, high = value.partition("..")
    return range(int(low), 1 + int((high or ceiling) if sep else low))


def choices(pool, faction):
    rolls = {i: [] for i in range(1, 6)}
    for values, grades, tag in re.findall(
            r"random_mission=(\d+(?:\.\.\d*)?),grade=(\d+(?:\.\.\d*)?)\},tag=" + faction + r"\] add (\w+)",
            script("random_mission")):
        if tag not in pool:
            continue
        for grade in interval(grades, 5):
            for roll in interval(values, 20):
                # Grade score 1 rerolls 5 and 6 into 1–4. High grades reroll 7–8 into 9–10.
                if grade == 1 and roll in (5, 6):
                    continue
                # For these pools 7–10 all refer to the same five-villager hunt.
                rolls[grade].append(tag)
    return rolls


def convert():
    exorcisms = hunts("curse")
    # No natural Grade 1 sorcerers in Modulo. Hold those hunts until their encounters are playable.
    requests = {k: v for k, v in hunts("sorcerer").items() if not k.endswith("_highgrade")}
    requests.update(villagers())
    rolls, watcher = choices(exorcisms, "!curse"), choices(requests, "curse")
    assert [len(v) for v in rolls.values()] == [4, 6, 6, 5, 6], rolls
    assert [len(v) for v in watcher.values()] == [9, 10, 10, 7, 6], watcher
    return {"hunts": {**exorcisms, **requests}, "rolls": rolls, "watcher": watcher}


if __name__ == "__main__":
    output = REPO / "src/main/resources/data/crb/missions.json"
    output.write_text(json.dumps(convert(), indent=2) + "\n")
