# Play Cursed Reality

Use Java 21 and a new Minecraft Java **1.21.1** instance. Back up existing worlds. Cursed techniques can damage blocks. The server setting `gameplay.griefing` controls destructive moves.

## Installation

[Download the preview](https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/tag/v0.1.0-preview.1). Import the **.mrpack** in a compatible launcher such as Prism. The pack lists the mod and dependencies with hashes. A launcher may ask for a manual download if it restricts GitHub downloads.

For a manual installation, install **NeoForge 21.1.219**. Put **crb-0.1.0-preview.1.jar** and the following libraries into the instance’s `mods` directory. For multiplayer, the server and every player should use the same versions. Install Free Camera API only on clients.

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

## Scope

This build is a combat preview. A selectable character means its input definitions are loaded. Individual moves can still lack a hit, transformation, summon or follow-up. Creation rolls, full survival progression, bosses, world generation, original clothing meshes, complete domain rules and the additional canon moves are unfinished. See [coverage](progress/PARITY.md) and [known issues](qa/defects.md). The source tooltips on inventory tokens describe the original add-on and can include actions still pending in Java.
