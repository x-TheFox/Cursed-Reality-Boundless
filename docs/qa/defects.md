# Observed defects

| ID | Reproduction | Severity | Slice | Resolution |
|---|---|---|---|---|
| 001 | Start the loopback harness with localhost on an IPv6-first system | 2 | Test harness | Pin both ends to 127.0.0.1 |
| 002 | Parse the Modulo domain_smash3 and domain_smash3_b flipbook steps | 2 | Particle rendering | Evaluate Molang on the step vector. Added regression coverage |
| 003 | Request an instant burst larger than the remaining client budget | 2 | Particle rendering | Check per particle |
| 004 | Give the prior Gojo kit and check missing inventory IDs in the server log | 2 | Content registration | Open |
| 005 | Use the prior build with any technique other than Limitless | 1 | Ability definitions | 17 techniques installed, coverage detailed in the ledger |
| 006 | Play speech/ab1 to completion and watch the animation log | 2 | Animation | Treat animation.cancel as a stop request |
| 007 | Compare the duration table with successful casts | 2 | Compiler | Replaced 58 inferred values with explicit source counters |
| 008 | A nearby nonparticipant receives personal effects from a world or radius selector | 1 | Multiplayer | Restrict visual potion cues and actor control to server membership. Keep area gameplay queries separate |
| 009 | Simulated player treats !nocts as a literal required tag | 3 | Unit test | Model negative tags in the test fixture and check both outcomes |
| 010 | Complete an Unlimited Void opening in a flat world | 1 | Domain lifecycle | Opening and cooldown alone do not keep the arena alive. Open |
| 011 | Cast Don't Move and read the first particle | 2 | Particle rendering | Correct camera-facing U axis. [Verified in-game](playtests/abilities/word2.png) |
| 012 | [CI](https://github.com/x-TheFox/Cursed-Reality-Boundless/actions/runs/50086156131) recorded a Spatial Warp target at 998 HP | 2 | Limitless | Target nearest the aim line in the first occupied search volume, lock its UUID, relocate the hold position and kick at counter 15. Two-target regression keeps the original damage assertion |

### Inventory sprites and first-use health

* A fresh survival Jogo profile produced 242 missing sprites. The shared atlas only scans the singular item directory. Explicit registration restored icons for the next survival run. 21 odd-sized source sprites also limited mip levels. AtlasIcons now creates separate compatible copies, keeping HUD art intact. ConvertedAssetsTest verifies each file, atlas reference and dimension.
* A kit could leave a new character with 20 health, below the 16 percent gate for Shrine. Applying endurance after a sync could also skip the attribute update. KitApplier now sets attributes before syncing and fills health on assignment. StarterGameTests checks the initial 320 HP of Gojo. Respawn restores the matching health pool.
