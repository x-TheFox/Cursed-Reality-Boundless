"""Compile domain transitions and resistance from Modulo's opening and clash dispatchers."""
import json
import re

from common import BP, REPO

ROOT = REPO / "src/main/resources"
DATA = ROOT / "data/crb"
ART = ROOT / "assets/crb"
# Opening, next function, projection, materialization counter, base lifetime, reach,
# barrier, add remaining CE, tint. Timers refer to the Deleter / domainactive
# handoff in the cited function. Short one-shot scenes do not have a next function.
ROUTES = """
flames/flames7 flames/jogo_domain iron_mountain 150 331 40 1 1 ff572e
idle_transfig/mahito_domain_start idle_transfig/mahito_domain perfection_domain 15 331 33 1 1 b188cf
idle_transfig/mahito_domain_start2 - perfection_domain2 0 110 33 0 0 cf90db
judgeman/deadlysentencing_start judgeman/deadlysentencing deadly_sentencing 67 1200 40 1 0 cda867
kashimo/lightning6 kashimo/kashimo_domain1 domain_barrier_inside 187 331 40 1 1 60daff
light/light_domain_start light/light_domain inverse_crossing 148 331 70 1 1 ecfdff
limitless/limitless6 limitless/gojo_domain void_eye 306 731 40 1 1 3677ff
limitless/limitless6a limitless/gojo_domain_quick void_eye 20 731 40 1 1 3677ff
limitless/limitless6b - void_eye 0 4 48 0 0 45abff
lovetrain/idledeathgamble lovetrain/idledeathgamble2 deathgamble 372 372 33 1 0 17e993
shikigami/shikigami12 shikigami/megumi_domain shadowgarden 144 200 33 0 1 464284
shikigami/shikigami12b shikigami/megumi_domain2 shadowgarden 205 331 33 1 1 8948ae
speech/speech_domain_start speech/speech_domain resonant_chamber 148 331 40 1 1 89dacc
sukuna/attacks/domains/shrine/start sukuna/attacks/domains/shrine/cutscene malevolent_shrine1 150 331 40 1 1 d21852
sukuna/attacks/domains/kitchen/start sukuna/attacks/domains/kitchen/cutscene malevolent_kitchen 150 600 200 0 1 d62336
sukuna/attacks/domains/incomplete/start sukuna/attacks/domains/incomplete/cutscene incomplete_shrine 80 1000 200 0 0 b53145
yuji/yuji_domain_start yuji/yuji_domain yuji_domain 148 331 40 1 1 f79e78
"""

def read(name):
    return (BP / "functions" / (name + ".mcfunction")).read_text(encoding="utf-8-sig")

def compile_domains():
    resistance = dict(re.findall(r"tag=deploy_(\w+)\] domain_resistance (\d+)", read("domain_clash_main")))
    entities = json.loads((ART / "jja/entities.json").read_text())
    book = json.loads((DATA / "ability_book.json").read_text())
    gates = {row["move"]: row for group in book.values() for key in group if key["domain"] for row in key["variants"]}
    result = {}
    for route in ROUTES.strip().splitlines():
        start, scene, projection, release, lifetime, reach, closed, bonus, color = route.split()
        source = read(start)
        flag = re.search(r"add deploy_(\w+)", source)[1]
        if scene != "-":
            transition = re.search(r"domainstart=(\d+)\}[^\n]*?players set @s domain (\d+)", source)
            trigger, duration = map(int, transition.groups())
            assert (ART / "move_scripts" / (scene + ".json")).is_file(), scene
        else:
            trigger, duration = (40 if projection == "void_eye" else 35), 0
            scene = ""
        entity = entities["ds:" + projection]
        model = entity["geometry"]["default"]
        texture = entity["textures"]["default"]
        assert all((ART / p[4:]).exists() for p in (model, texture))
        animation = next((a for a in entity["animations"].values() if "file" in a), {})
        title = gates[start]["name"]
        if title == "Domain Expansion":
            title = "Blinding Tempest"
        result[start] = dict(name=title, family=flag, projection=projection, scene=scene, trigger=trigger,
                             duration=duration, release=int(release), lifetime=int(lifetime), radius=int(reach),
                             closed=bool(int(closed)), extend=bool(int(bonus)), resistance=int(resistance[flag]),
                             color=int(color, 16), model=model, texture=texture, anim=animation.get("animation",""),
                             file=animation.get("file",""))
    assert result.keys() == gates.keys()
    (DATA / "domains.json").write_text(json.dumps(result, indent=2) + "\n")

if __name__ == "__main__":
    compile_domains()
