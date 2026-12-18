# Source parity matrix

This checklist tracks verified behavior against the supplied Modulo 1.82 pack. An absent row counts as unverified. The [port ledger](../progress/PARITY.md) lists earlier work, open limitations and links to other captures. The [ability inventory](../progress/abilities.md) tracks input coverage. It does not establish move fidelity.

Paths start in the behavior pack. Java paths are relative to `src/main/java/io/github/xthefox/crb`. Tests below are in `gametest/` unless marked JUnit. A dash means the feature has no such output. Pending checks keep a row open.

## Progression

| Source | Feature | Target | Values | Visual | Audio | Camera | Notes |
|---|---|---|---|---|---|---|---|
| `functions/{add_scores,menu_finalscreen,expadd,level_up,_scores}.mcfunction` | Starting points, XP and grades | `progression/{Progression,Grade}.java`, `core/ServerEvents.java` | ProgressionTest (JUnit), ProgressionGameTests | [Promotion](playtests/progression/levelup.png) | Pending | — | [ADR 18](../adr/0018-progression.md) preserves higher kit grades. Full progression run pending. |
| `scripts/statsbook.js`, `functions/point_{strength,agility,endurance,energy}.mcfunction` | Stats Manual | `client/input/StatsScreen.java`, `command/PlayerCommands.java`, `progression/Progression.java`, `item/PackItems.java` | ProgressionGameTests | [Screen and purchases](playtests/progression/) | — | — | Java slider and command. Pointer input pending. |
| `functions/{_scores_blackflash_roll,blackflash1,blackflash2,blackflash3,blackflash4,blackflash_first}.mcfunction` | Black Flash XP, first bonus and Zone timing | `combat/Melee.java`, `technique/Techniques.java`, `progression/Progression.java`, `tools/jja/timelines.py` | ProgressionGameTests, CombatGameTests | Pending | Pending | Pending | Four variants. Counter 5 pays XP. The move engine owns the unconditional tick decrement. |

## Ordinary curses

See the [25 source-to-registry rows, screenshots and death test](playtests/encounters/) for individual mappings. [ADR 19](../adr/0019-curse-encounters.md) documents the Java density limit, follow distance and sound, particle and animation differences.

| Source | Feature | Target | Values | Visual | Audio | Camera | Notes |
|---|---|---|---|---|---|---|---|
| `entities/curses/*.json`, matching RP client entities | 25 ordinary curses | `curse/{Curses,Curse,LethalPoison}.java`, `client/CurseRenderer.java`, `data/crb/curses.json` | CurseGameTests, CurseAssetsTest (JUnit) | [Model checks](playtests/encounters/) | Pending | Pending | Walking pursuit, poison and flight state tested. Scripted attacks, full flight and animation fidelity pending. |
| `spawn_rules/*.json` | 22 biome rules | `tools/jja/curses.py`, `data/crb/neoforge/biome_modifier/curses_*.json`, `curse/Curses.java` | CurseGameTests, CurseAssetsTest | [Daylight check](playtests/encounters/) | — | — | Light gates and biome membership checked. Nether, cave and shoreline field checks pending. |
| Death events in `entities/curses/*.json` | XP, sounds and particle sequences | `curse/Curse.java`, `progression/Progression.java` | CurseGameTests | [Azure Flames XP](playtests/encounters/cursepay.png) | Pending | — | Ordinary XP within 20 blocks. Special drops, helper actions and full effect verification pending. |
