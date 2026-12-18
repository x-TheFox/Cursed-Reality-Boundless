# A 30-curse mission

Dedicated NeoForge 21.1.219 server, Java 21, Minecraft 1.21.1. The operator supplied a fresh Absorption profile, put each test item into the main hand and controlled target location. The survival client invoked the normal item-use and screen mouse handlers. The server rolled the assignment.

| Step | Observation |
|---|---|
| Use the Stats Manual, click the slider near the right edge, then click Invest | [Preview of two Endurance](investready.png) followed by [two applied and zero points left](investspent.png) |
| Use the Missions Phone | [Call pose](phonecall.png), [black fade](callfade.png), then [normal pose with a 30 low-grade curse assignment for 100 XP](assigned.png) |
| Summon a centipede curse 24 blocks away and kill it by command. Use the phone again | [One credit and the same assignment](huntprogress.png). The mob dispatches Grade 3 credit within 30 blocks. Ordinary XP stops at 20. |
| Repeat with 29 more centipedes at that distance and use the phone again | [Mission complete, +100 XP and cooldown](huntcomplete.png). The server log recorded one completion. |
| Open the Stats Manual | [Level 4, 4/36 XP, 330 CE and three points left](huntstats.png). The first three thresholds cost 30 + 32 + 34. The earlier investment persisted. |

This accelerated check isolates mission credit from the ordinary XP handler. It does not verify 30 manual combat kills, sound reproduction or the entire campaign. MissionGameTests also exercise two mock players with competing and distinct tags, the 75-block boundary, a mismatched credit grade, the 50th-tick assignment, repeat use, duplicate completion, voluntary cancellation and death reset. HuntTableTest checks the five source grade pools, target availability and the translated objective for each hunt.
