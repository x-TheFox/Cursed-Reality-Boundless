# Modulo presentation smoke test • 2026-12-17 UTC

Local Java 21 build passed 52 unit tests and 15 required server GameTests. A dedicated NeoForge 21.1.219 server and two independent Minecraft 1.21.1 clients ran on loopback using the development launch classpaths, a flat creative world and software OpenGL. The development profile is restricted to a local test server. Do not expose an offline server.

Use [the observer script](observer.txt) with the name Observer and [the caster script](engine.txt) with the name Dev. Launch the observer first. Begin Dev's script once both clients are in the world. The observer must see the other player pose and a burst at their hands while keeping the original crosshair, empty inventory and first-person arm. The caster must see their own cooldown. After impact the golem must die and the observer's camera must remain under local control.

Both accounts joined at 00:00 UTC. The cast was accepted and both clients saw the charge and the end of the move. The golem dropped loot. Neither client crashed and both disconnected normally. The server reported two unregistered kit IDs, tracked in [defect 004](../../defects.md). The offline clients could not fetch the account service public key. This is a local smoke test with one active cast. Domain participants, high latency, saturation and other spell branches still need coverage.

![Caster](caster.png)
![Observer](observer.png)
![Impact](impact.png)
