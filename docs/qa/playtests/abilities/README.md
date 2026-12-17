# Ability book • 2026-12-17, 00:13–00:20 UTC

Two clients connected to the local dedicated server using independent directories. [Caster script](casts.txt) and [observer script](spectate.txt) use named development players. Join the observer before the teleport command or position Observer at −5.5, −60, −2.5 looking toward the caster. Let Dev give the test kits, cast through the same action payload as the keys and finish. [Lettering check](lettering.txt) repeats the speech cast after the orientation correction.

| Test | Observed result | Remaining scope |
|---|---|---|
| Jogo, key 1 | Wildfire, animation and icon sweep, 5,000 → 4,800 CE | Multi-target damage, branch timing |
| Sukuna, sneak + 1 | Rapid Dismantle pose and slashes, 9,000 → 8,800 CE | Projectile routing, adaptation and follow-ups |
| Inumaki, key 1 | Speech glyph, 1,800 → 1,725 CE. First run exposed a reversed word and an unresolved cancel animation. Retest shows readable text and no lookup error | Audio and target immunity |
| Gojo, key 6 | White ring, both views. Observer retains first-person arm and crosshair. Caster pays 40 after meeting the 800 threshold. | Scene beyond opening and domain mechanics |

Runtime logs still report unregistered kit equipment in this slice. The development accounts have no external authentication. Their key fetch warning is unrelated to spell playback. The observer joined on different ticks in the two runs, so captures are indexed by the matching scene.

![Wildfire Flames](flames16.png)
![Rapid Dismantle](shrine12.png)
![Cursed Speech after the UV correction](word2.png)
![Opening from behind the caster](void56.png)
![Opening from the observer](moves2.png)
