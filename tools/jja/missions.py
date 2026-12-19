"""Extract the ordinary sorcerer hunt pool, eligibility ranges and completion rewards."""
import json
import re

from common import BP, REPO

BASE = BP / "functions/missions"


def script(path):
    return (BASE / (path + ".mcfunction")).read_text(encoding="utf-8-sig")


def hunts():
    result = {}
    for grade in range(1, 5):
        credit = script(f"credit/killcredit_grade{grade}curse")
        matches = re.findall(r"if entity @p\[tag=(killquest_\d+curses?_\w+grade),r=(\d+)\]", credit)
        for tag, radius in matches:
            rule = re.search(tag + r",scores=\{mission_credit=(\d+)\.\.\}\] at @s run function missions/rewards/(\w+)", credit)
            assert rule, tag
            amount, reward = rule.groups()
            path = "rewards/" + reward
            xp, = re.findall(r"scoreboard players add @s expadd (\d+)", script(path))
            data = result.setdefault(tag, dict(target=int(amount), source="functions/missions/" + path + ".mcfunction",
                                                xp=int(xp), ranges={}))
            assert data["target"] == int(amount) and data["xp"] == int(xp)
            data["ranges"][grade] = int(radius)
    assert len(result) == 9
    return result


def convert():
    pool = hunts()
    rolls = {i: [] for i in range(1, 6)}
    for roll, grades, tag in re.findall(
            r"random_mission=(\d+),grade=(\d+(?:\.\.\d*)?)\},tag=!curse\] add (\w+)", script("random_mission")):
        if tag not in pool:
            continue
        low, sep, high = grades.partition("..")
        for grade in range(int(low), int((high or 5) if sep else low) + 1):
            # Grade score 1 rerolls 5 and 6 into 1–4 before assignment.
            if grade != 1 or int(roll) not in (5, 6):
                rolls[grade].append(tag)
    assert [len(v) for v in rolls.values()] == [4, 6, 6, 5, 6], rolls
    return {"hunts": pool, "rolls": rolls}


if __name__ == "__main__":
    output = REPO / "src/main/resources/data/crb/missions.json"
    output.write_text(json.dumps(convert(), indent=2) + "\n")
