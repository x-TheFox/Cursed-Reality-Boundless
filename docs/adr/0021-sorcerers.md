# 21. Sorcerer encounters and curse missions

## Evidence

* The male and female sorcerers under `entities/` have ordinary, Grade 2 and Grade 1 forms. The first two tiers have overworld monster rules in `spawn_rules/`. Grade 1 is summoned by functions including `missions/high_sorcerer_quest2` and `capture_point_curse_random_spawn`. The faceless entity is a separate abnormal encounter.
* RP `entity/entities/` binds a transparent default texture and uses render controllers for skin, hair, eyes, uniform and accessories. Every part has its own geometry, pivot and UV scale. Shared joint names allow each part to follow the same pose.
* The ordinary `mobs/sorcerer_death` calls both Grade 3 and Grade 4 credit functions. This could count a single death twice for low-grade hunts. The two higher tiers call missing `mobs/grade1_sorcerer_death` and `mobs/grade2_sorcerer_death` files. The matching `missions/credit/killcredit_grade*sorcerer` functions are present. Faceless calls `mobs/watcher_spawn` instead.

## Decisions

| Option (5 best) | Asset fidelity | Server authority | Model variation | Cost per render |
|---|---:|---:|---:|---:|
| Flatten all combinations into a texture atlas | 2 | 5 | 2 | 5 |
| Pose the existing GeckoLib geometries in layers | 5 | 5 | 5 | 3 |

Use the supplied geometries directly and select stable appearance variants from entity UUIDs. Limit natural groups via a separate local population control in the same area used in ADR 19. Keep authored HP and maximum HP distinct, clamping the abnormal 75/70 pair at its maximum. Use native pursuit for curses, flagged enemies and undead. Treat the missing higher-grade hooks as source defects. Dispatch the corresponding existing credit function and expose the difference in the QA matrix. Deduplicate participation by player and active assignment when both credit selectors match. Never pay exorcism credit for a sorcerer. Keep the abnormal entity out of the credit pool.

Until Grade 1 encounters can be reached in survival, only offer the curse-side low and medium hunts. Their targets have natural spawn rules. Older saves have no active curse-aligned hunt. Keep entity IDs registered when disabling spawning to preserve saved entities.
