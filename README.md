# Cursed Reality: Boundless

A work-in-progress NeoForge port of Heroic Productions’ **Jujutsu Awakening** for Minecraft Java 1.21.1. Preview 3 adds 25 ordinary curses, nine phone missions, character levels, promotions and a Stats Manual. The full parity release is still in development. See the [coverage ledger](docs/progress/PARITY.md) and [credits](docs/ATTRIBUTION.md).

## Play the preview

1. Use Java 21 and a new instance. [Download the preview](https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/tag/v0.1.0-preview.3) and import the `.mrpack` into a compatible launcher. [Manual installation and server setup](docs/PLAY.md) are also available.
2. Join a new world. Press **H** or run `/jjk start`. Your choice persists after death. In multiplayer, named techniques can already belong to someone else.
3. Press the **grave accent** key to enter combat. Try **1–5** for moves and **6** for a domain. Use `/jjk skills` to find variants. Test destructive moves away from builds.
4. Use the Missions Phone or `/jjk mission` as a sorcerer. Check your Stats Manual or run `/jjk stats` to spend points.

[Ordinary curses](docs/qa/playtests/encounters/) · [Phone missions](docs/qa/playtests/missions/) · [Ten Shadows screenshots](docs/qa/playtests/shadows/) · [Swaps and Power Punch](docs/qa/playtests/techniques/)

![First character menu](docs/qa/playtests/roster/create.png)

* Plan and progress: [MASTER_PLAN.md](MASTER_PLAN.md)
* Research: [architecture_and_research/](architecture_and_research/)
* Asset and research tooling: [tools/jja/](tools/jja/)

The original addon is expected next to this repository at `../JJA RP AND BP` (override with `JJA_ROOT`) when regenerating assets.

## Building

```bash
./gradlew build
```

Runs the unit tests and the server GameTests. `./gradlew runClient` starts a dev client.

## Admin quick start

Operators (permission level 2) can give a player a preset.

```
/crb kit give <player> crb:gojo        # Limitless (max) + Six Eyes + RCT + outfit
/crb kit give <player> crb:sukuna      # Shrine, 20 fingers
/crb kit give <player> crb:yuji        # Soul Shrine, Sukuna's vessel with 1 finger
/crb kit list
/crb owner list                         # who owns which unique technique
/crb owner release crb:limitless
```

By default (`uniqueTechniques = CANON` in the server config) each named character's technique belongs to the first player who gets it. See [research doc 06](architecture_and_research/06_kits_uniqueness_and_admin.md) for every command and kit.

## Visual checks (dev harness)

Scripted screenshots of any move, for checking cinematics without playing by hand:

```bash
./gradlew runHarnessServer
```

```bash
./gradlew runHarnessClient -PcrbHarness=$PWD/tools/harness/hollow_purple.txt
```

Scripts (`tools/harness/*.txt`) run commands, wait on a move's own clock (`waitmove 56`), aim the camera and take screenshots into `run/screenshots/harness/`. Examples from the current build are in [docs/progress](docs/progress/).
