# 20. Phone missions and exorcism credit

## Scope

Start with the nine ordinary sorcerer hunts. Use the corresponding rows in `functions/missions/random_mission.mcfunction`, including repeated entries. Keep the reroll for grade score 1. Limit the draw to supported hunts until the other targets and locations can be completed. This changes the odds. Cap Calamity at the highest defined mission pool. Curse-aligned profiles need the separate sorcerer NPC targets. Do not assign them an exorcism. Preview kits grant a phone in place of the pending `mobs/cursed_doll_death` sequence.

| Implementation (5 best) | Source timing | Per-player state | Server authority | Existing saves |
|---|---:|---:|---:|---:|
| Shared scoreboard with tags | 5 | 3 | 4 | 3 |
| Named counters and cooldowns in the sorcerer attachment | 5 | 5 | 5 | 5 |

## Timing and credit

* `missions/{phone,missions_assign}` starts a 60-tick call. Apply stun through tick 25, fade at tick 24, assign at tick 50. The camera belongs to the caller. Allow the call to finish after a slot change to avoid a stuck calling state. Use the phone again to see progress. Cancellation uses a separate explicit command with a penalty warning on the progress display.
* `missions/credit/killcredit_grade{1..4}curse` selects the nearest eligible participant separately for each quest tag. Grade 4 reaches 75 blocks. The other three reach 30. The curse event supplies the credit grade. Native XP remains independent. Clear the active tag before granting completion XP so an extra kill cannot pay twice.
* `remove_scores` counts down `missionsCD` only while inactive. It holds at 1200 during the hunt. Reward scripts write a different `missionCD` score of 200. Follow the counter actually read by the phone. Honor the server cooldown switch. Voluntary cancellation halves current XP per `missions/cancel_missions`. Respawn clears progress without that penalty and starts a 30-tick cooldown per `stat_give`.
* Store active hunts using the BP tag names, independent of map order. Older saves start with no active hunt. Rolling back leaves inert counters and the previously registered phone item.
