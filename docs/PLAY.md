# Play Cursed Reality

Use Java 21 and a new Minecraft Java **1.21.1** instance. Back up existing worlds. Cursed techniques can damage blocks. The server setting `gameplay.griefing` controls destructive moves.

## Installation

[Download the preview](https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/tag/v0.1.0-preview.3). Import the **.mrpack** in a compatible launcher such as Prism. The pack lists the mod and dependencies with hashes. A launcher may ask for a manual download if it restricts GitHub downloads.

For a manual installation, install **NeoForge 21.1.219**. Put **crb-0.1.0-preview.3.jar** and the following libraries into the instance’s `mods` directory. For multiplayer, the server and every player should use the same versions. Install Free Camera API only on clients.

| Dependency | Version | Side |
|---|---|---|
| [GeckoLib](https://modrinth.com/mod/geckolib/version/Grwn5rUB) | 4.9.3 | Both |
| [Player Animation Library](https://modrinth.com/mod/player-animation-library/version/yjxtkvnD) | 1.1.6 | Both |
| [SmartBrainLib](https://modrinth.com/mod/smartbrainlib/version/O5EpeqI3) | 1.16.11 | Both |
| [Veil](https://modrinth.com/mod/veil/version/IpGnlNgK) | 4.5.2 | Both |
| [Free Camera API](https://modrinth.com/mod/free-camera-api/version/YPlk2vkI) | 3.2.0 | Client |

The preview includes converted JJKA 1.82 Modulo resources. Players do not need the Bedrock packs.

## First fight

* Press **H** or enter `/jjk start`. Choose once. The server reserves unique techniques. A server owner can disable starter kits with `gameplay.starterKits`.
* For a first test, pick Satoru Gojo with `/jjk start gojo` if available. Find open space, put away held items, and toggle combat with **grave accent**. Use **1** to toggle Infinity or **2** for Lapse Blue. Face a mob and try **4** while airborne for Spatial Warp.
* Press **Shift+6** for quick Unlimited Void. Press **6** again to dismiss an active domain. **C** casts Simple Domain, **Shift+C** activates reverse cursed technique. Each requires an unlock.
* Use **H** or the scroll wheel to change technique pages. Use **1–5** for moves, **6** for the domain, **R** for a combat style art, **left Alt** to dash and **V** to evade. Controls can be rebound in Minecraft.
* `/jjk skills` shows input combinations and base energy costs. The list includes locked variants. Check your current technique and CE with `/jjk state`. Operators can assign a replacement with `/crb kit give <player> crb:gojo`. A forced grant can transfer another player's unique claim.

## Level up and take a mission

1. Choose a sorcerer such as Absorption. Look in the main inventory for the **Missions Phone** and **Stats Manual**. Use the phone or run `/jjk mission`. A short call and fade precede the assignment. Using the phone again shows the current target, progress and reward.
2. Hunt the indicated grades. Ordinary curses can appear in daylight. Look for low-grade targets in the Overworld. The Azure Flames curse spawns in soul sand valleys. Natural spawns require hostile spawning and a difficulty above Peaceful.
3. Stay within 20 blocks of a defeat for ordinary XP. Only the nearest eligible player gets it. Mission credit is separate. The nearest eligible player per assignment can get credit within 30 blocks, or 75 for Grade 4 credit. The original events count a few Grade 4 types toward Grade 3 credit. See [the table](qa/playtests/encounters/).
4. Completion starts a 60-second cooldown by default. **`/jjk mission cancel` halves your XP toward the next level.** Death clears the hunt and starts a short cooldown. You keep your level and investments.
5. Open the Stats Manual or use `/jjk stats`. Choose a stat, move the slider and press **Invest**. The command alternative is `/jjk invest endurance 2`. Other choices are `strength`, `agility` and `energy`. Promotion milestones are levels 30, 80, 150, 250 and 600. Higher kit grades are preserved.

Server owners can tune `gameplay.expMultiplier`, `gameplay.missionCooldowns`, `gameplay.mobEvents` and `gameplay.localCurseLimit`. The last option defaults to eight living curses in a box extending 64 blocks horizontally and 32 vertically around the spawn candidate. Zero removes that extra limit. Use `mobEvents=false` to disable natural curse spawns.

## Try the techniques

Choose one preset in a fresh world. Use the grave accent key to toggle Combat Mode and put away held items. Both clients and servers need Preview 3 for the new entity types and Stats Manual.

* **Megumi** has the tame traits. Press **3** for both Divine Dogs, **1** for Rabbit Escape, **2** for Toad, **4** for Nue or **5** for Great Serpent. On page two, **1–5** are Piercing Ox, Max Elephant, Round Deer, Mahoraga and Agito. Use a clear area. The largest summons are easier to see in third person. The same summon replaces the previous one. Leaving the world or changing technique ends it.
* **Todo** can face a living target and press **1** on the ground to exchange positions. Press **G** to mark a target. Aim at a second and press **Shift+1** to swap those two. Mark the same target again or aim into empty space and press **G** to clear. Protected targets, unloaded chunks and insufficient space can prevent a swap.
* **Absorption** stores whole points of damage taken. In Creative, sneak to charge. The counter appears above your CE. Grounded **1** costs at least five stored charge and 50 CE for Power Punch. Stored charge and CE decay every five seconds while charged.
* **Pain Killer** applies Resistance III and shortens long stuns. Press **1** on yourself or aim a few blocks ahead and press **Shift+1** for others. Duration scales with remaining CE.

## Scope

This build is a development preview. Only the nine ordinary sorcerer hunts are offered. Curse-side assignments, landmarks, special missions and the initial phone quest remain in development. A selectable character means its input definitions are loaded. Individual moves can still lack a hit, transformation, summon or follow-up. Creation rolls, full survival progression, bosses, world generation, original clothing meshes, complete domain rules and the additional canon moves are unfinished. See [coverage](progress/PARITY.md) and [known issues](qa/defects.md). The source tooltips on inventory tokens describe the original add-on and can include actions still pending in Java.
