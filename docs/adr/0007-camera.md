# 0007 · Participant camera and independent world effects

**Accepted.** A radius selector in the source is insufficient evidence that someone wants their camera moved. In Modulo, BP/functions/light/light_domain.mcfunction uses absolute height as well as caster offsets. BP/functions/_self_cmds.mcfunction sends even the double-jump shake to nearby players. See the [audit program](../../tools/jja/camera_audit.py).

| Option | NeoForge fit | Cost | Per-viewer control | Maintainability | Choreography |
|---|---:|---:|---:|---:|---:|
| Repeated server spectator swaps | 3 | 2 | 4 | 2 | 1 |
| Client pose track through Free Camera API and camera event hooks | 5 | 5 | 5 | 4 | 5 |
| General-purpose recording/playback mod | 2 | 3 | 3 | 2 | 4 |

These are design scores out of five. Use the existing [Free Camera API](https://modrinth.com/mod/free-camera-api) 3.2.0 modifier, FOV/angle events and normal GUI layers for effects. A filmstrip is a sequence of source glyph cells. Preserve their colors and alpha in a direct texture. Project movement and orientation from the previous shot's pose at the next logical tick. Rendering more frames must never change that path. Only a local cast or a server-addressed shared scene may drive point of view. Tracking world animation or audio confers no permission to move a view. A preference disables scripted camera presets and free-camera shots, and a separate preference disables impact frames.

Camera ownership ends on interruption, despawn, level transition, disconnect or timeout. Keep the original view type. The cost of this choice is a client dependency. A broken camera bridge can be disabled with the presentation configuration while world effects remain visible. See [NeoForge client events](https://github.com/neoforged/NeoForge/tree/1.21.1/src/main/java/net/neoforged/neoforge/client/event) and the [pinned environment](../../gradle.properties).
