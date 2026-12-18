# Ordinary curses on NeoForge 21.1.219

The local 1.21.1 dedicated server ran a flat world. A creative client summoned each type with AI disabled for the model check. Entries are listed left to right. All six groups rendered with textures. The last two groups needed closer or wider framing for individual shapes. Still frames do not establish animation timing.

| View | Summoned registry paths |
|---|---|
| [Group 1](mobrow0.png) | `brute`, `brute2`, `brute3`, `brute4` |
| [Group 2](mobrow1.png) | `centipede_curse`, `centipede_grade1`, `grasshopper_curse`, `azureflames_curse` |
| [Group 3](mobrow2.png) | `hair_curse`, `lizard_curse`, `sharko`, `creepy` |
| [Group 4](mobrow3.png) | `gremlin_curse1`, `mouth_curse`, `mushroom_curse`, `mushroom_curse_big` |
| [Group 5](mobrow4.png) | `snail_curse`, `longshroom_curse`, `leech_curse` |
| [Group 6](mobrow5.png) | `flyhead`, `flyhead2`, `flyhead3`, `flyhead4`, `kiss_fish`, `ray` |

## Death rewards

The operator gave a fresh Absorption profile, switched to survival, summoned an Azure Flames curse eight blocks ahead and killed it by command. This tests the death handler, including non-melee kills. [The promotion appeared](curseburst.png), then [the manual](cursepay.png) showed Level 6, 30/40 XP, seven points and a 350 CE cap. The first five thresholds consume 170 of 200 XP.

## Values and assets

The following numbers are from the generated records, checked against registered Java entities in CurseGameTests. Paths are relative to the behavior pack. Each registry path maps to the corresponding key in [curses.json](../../../../src/main/resources/data/crb/curses.json) and the same resource ID in the crb namespace. Grade and credit are independent source fields. The converter preserves e.g. a Grade 4 centipede which dispatches Grade 3 credit.

| Registry path | Definition | Spawn rule | HP | Attack | Grade / credit | XP |
|---|---|---|---:|---:|---|---|
| `azureflames_curse` | `entities/curses/azureflames_curse.json` | `spawn_rules/azureflames_curse.json` | 175 | 5 | 1 / 1 | 200 |
| `brute4` | `entities/curses/brute (3).json` | `spawn_rules/brute - Copy - Copy - Copy.json` | 70 | 1 | 2 / 2 | 10 |
| `brute3` | `entities/curses/brute - Copy - Copy.json` | `spawn_rules/brute - Copy - Copy.json` | 70 | 1 | 2 / 2 | 8–14 |
| `brute2` | `entities/curses/brute - Copy.json` | `spawn_rules/brute - Copy.json` | 70 | 1 | 2 / 2 | 8–14 |
| `brute` | `entities/curses/brute.json` | `spawn_rules/brute.json` | 70 | 1 | 2 / 2 | 8–14 |
| `centipede_curse` | `entities/curses/centipede_curse.json` | `spawn_rules/centipede_curse.json` | 6 | 2 | 4 / 3 | 4–8 |
| `centipede_grade1` | `entities/curses/centipede_grade1.json` | `encounter` | 250 | 2 | 1 / 1 | 180 |
| `creepy` | `entities/curses/creepy.json` | `encounter` | 80 | 25 | 1 / 1 | 300 |
| `flyhead3` | `entities/curses/flyhead - Copy - Copy.json` | `spawn_rules/flyheads - Copy (3).json` | 3 | 0 | 4 / 4 | 2 |
| `flyhead2` | `entities/curses/flyhead - Copy.json` | `spawn_rules/flyheads - Copy.json` | 3 | 0 | 4 / 4 | 2 |
| `flyhead` | `entities/curses/flyhead.json` | `spawn_rules/flyheads.json` | 3 | 0 | 4 / 4 | 2 |
| `flyhead4` | `entities/curses/flyhead4.json` | `spawn_rules/flyheads - Copy (2).json` | 3 | 0 | 4 / 4 | 2 |
| `grasshopper_curse` | `entities/curses/grasshopper_curse.json` | `encounter` | 100 | 3 | 2 / 2 | 10–15 |
| `gremlin_curse1` | `entities/curses/gremlin_curse1.json` | `spawn_rules/gremlin_curse1.json` | 6 | 2 | 4 / 3 | 1–3 |
| `hair_curse` | `entities/curses/hair_curse.json` | `spawn_rules/hair_curse.json` | 40 | 1 | 3 / 3 | 4–6 |
| `kiss_fish` | `entities/curses/kiss_fish.json` | `spawn_rules/kiss_fish.json` | 4 | 3 | 4 / 4 | 1–2 |
| `leech_curse` | `entities/curses/leech_curse.json` | `spawn_rules/leech_curse.json` | 4 | 2 | 4 / 3 | 4–8 |
| `lizard_curse` | `entities/curses/lizard_curse.json` | `spawn_rules/lizard_curse.json` | 80 | 8 | 2 / 2 | 8–14 |
| `longshroom_curse` | `entities/curses/longshroom_curse.json` | `spawn_rules/longshroom_curse.json` | 75 | 7 | 3 / 3 | 4–7 |
| `mouth_curse` | `entities/curses/mouth.json` | `spawn_rules/mouth_curse.json` | 20 | 6 | 3 / 3 | 2–4 |
| `mushroom_curse` | `entities/curses/mushroom_curse.json` | `spawn_rules/mushroom_curse.json` | 8 | 2 | 3 / 3 | 4–6 |
| `mushroom_curse_big` | `entities/curses/mushroom_curse_big.json` | `spawn_rules/mushroom_curse - Copy.json` | 75 | 7 | 3 / 3 | 5–8 |
| `ray` | `entities/curses/ray.json` | `spawn_rules/ray.json` | 12 | 4 | 4 / 4 | 1–2 |
| `sharko` | `entities/curses/sharko.json` | `spawn_rules/sharko.json` | 85 | 4 | 2 / 2 | 15–23 |
| `snail_curse` | `entities/curses/snail_curse.json` | `spawn_rules/snail_curse.json` | 8 | 1 | 4 / 4 | 1–2 |

## Natural spawning and density

Set `spawn-monsters=true`, Normal difficulty, clear weather and noon in a flat world. Use a creative player at a fresh location with mob spawning enabled. After a 320-tick client wait, tag each registered natural type within 85 blocks. Sum the server's tag counts, before any manual summons.

| Trial | Region center X, Z | Types observed | Curses in range |
|---|---|---:|---:|
| Vanilla cap alone | 2700, 650 | 13 | 64 |
| Default local limit 8 | 3700, 650 | 11 | 28 |

The limit applies at each spawn candidate. Several groups can coexist within the larger observation radius. This pair of samples shows actual daytime spawning. It is insufficient to establish long-term population balance. See [flyheads and centipedes](cappeddaytime1.png) and [two mushroom variants](cappeddaytime2.png). The second pass also included separate staged views of [Longshroom](cappedlongshroom.png) and [Lipsfish and Ray](cappedrayfish.png).

The GameTest server also found a live AI-controlled mushroom curse acquired a stationary cow, pursued it and inflicted poison. Summoning remained possible with a full local population. Source brightness ranges, group sizes, mission grades and the weights are serialized in the generated records or biome modifiers.
