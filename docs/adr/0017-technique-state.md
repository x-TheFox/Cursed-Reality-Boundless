# 17. Boogie Woogie, Absorption and Pain Killer

## Source behavior

* `boogie_woogie/boogie_woogie` selects on an item punch. `select_target`, `swap`, `swap_notarget` and `swap_others` use matching scoreboard IDs and five-block detection steps. `boogie1` and `boogie2` swap at 3. `boogie3` attempts at 20 and continues at 1001 on success.
* `absorption/absorption` compares health samples, caps at 3,000, charges in Creative while sneaking and drains every 100 ticks. The selectors read *successive* results. `absorption1–8` add, divide and spend at separate frames. A Power Punch starting at 50 drops to 45 on first contact and misses the second threshold.
* `small_cts/painkiller_self` and `painkiller_other` apply on frame 7. `painkiller` grants Resistance III for a second while the score remains positive, with a further one-tick reduction to idle stuns of at least 22.

## Decision

| Option (5 strongest) | Safety | Fidelity | Maintenance | Network cost |
|---|---:|---:|---:|---:|
| Mirror global selectors and scoreboard IDs | 2 | 4 | 2 | 3 |
| Store a UUID per player life, existing profile counters and cooldowns | 5 | 4 | 4 | 5 |

Use a server-only mark and the existing rate-limited input channel. The client supplies a button press. The server finds a living target, checks protection, dimensions, world border, chunks and both destinations before a swap. Mapped G replaces the Bedrock item punch. This preserves empty-hand melee. No cross-world swaps or loading distant chunks. Fresh targets need line of sight. A previously marked entity can be selected across cover. Preserve each actor's facing. Exclude passengers, vehicles, armor stands, protected players and other nonliving targets.

Use whole post-mitigation damage points for charge. Sync changes through the existing player profile and move score channels. Apply bonus damage inside the existing hit batch, then subtract the charge. Keep the 100-tick timer separate from ability cooldowns by name. The HUD shows charge. Attach the painkiller duration to the receiving entity. Use the same vanilla resistance effect for players and mobs.

## Boundaries and rollback

[Client observations](../qa/playtests/techniques/) cover direct and marked swaps, earning and spending charge. The pressure, grab, beam, brother, feint, pebble and kick helper routines still need comparison. No special clash or domain exemptions are added here. The mark expires on logout or death. Remove the three technique hooks, HUD field, damage and tick listeners, and mark key to roll back. Profile counters are optional keys and existing saves need no conversion.
