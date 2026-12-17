# ADR 0009 • Replicate confirmed moves and grant cameras per viewer

## Status

Accepted for protocol `2` on NeoForge 21.1.219. Replaces the proposed radius policy and unconfirmed movement in [research note 05](../../architecture_and_research/05_networking_and_authority.md). Dedicated server and two-client verification remain separate release criteria.

## Context

The pre-change helper scanned every player in the level and guessed tracking from distance. Minecraft's real tracking set also depends on chunk delivery, view distance and whether the entity can be broadcast to that player. A spectator who can see an animation need not take over the caster's camera.

In the pre-migration Java assets, 405 of 1,031 `camera_set` cues and 191 of 377 `camera_fade` cues specified a radius. These figures count the `audience` or fallback `target` of each entry under `assets/crb/move_scripts` in the original checkout. They describe the migration risk. They do not count raw commands in 1.82. For example, the supplied 1.82 `functions/_self_cmds.mcfunction` lines 48–58 send a double-jump shake to everyone within five blocks, alongside four world particles.

## Options considered

Scores run from 1 (weak) to 5 (strong). Network cost is estimated from event frequency and payload shape.

| Dispatch | 1.21.1 fit | Performance | Multiplayer | Maintenance | Fidelity | Deciding trade-off |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| Server issues one packet per cue per player | 5 | 2 | 4 | 3 | 4 | Precise targeting, but network and queue pressure scale with frame density. |
| Tracking-based script start, changed conditions, end and direct participant grant | 5 | 5 | 5 | 4 | 5 | Local playback needs matching assets and a deadline. The server selects each viewer. |
| Replicate all state through synchronized attachments | 5 | 3 | 3 | 3 | 3 | Useful for stable public values. Replaying ordered jumps and one-shot events needs another mechanism. |

| Local movement | 1.21.1 fit | Performance | Multiplayer | Maintenance | Fidelity | Deciding trade-off |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| Wait for vanilla motion | 5 | 5 | 5 | 5 | 2 | Every input incurs a full round trip before any response. |
| Predict physical displacement before server acceptance | 3 | 4 | 2 | 2 | 4 | Immediate but can apply the same impulse twice or require position rollback on rejection. |
| Predict a short, collision-checked view offset and reconcile to server motion | 5 | 4 | 5 | 4 | 4 | Immediate first-person response, with a bounded visual lead. Actual displacement still depends on the server. |

## Decision

- Use mandatory directional play payloads, typed stream codecs and main-thread handlers. Keep the profile owner-only. Gather world viewers through `chunkMap.getPlayersWatching(entity)`, add the player caster once, and check negotiated channels per connection. Actor identity comes from the payload context.
- Start a public presentation for a confirmed move. Bind changes and termination to the same run. A tracker may show world effects. The caster may receive personal screen effects. Other participants require an explicit server decision for that viewer and run. Removing membership must release its personal effects without ending the underlying world animation.
- Send the current counter when tracking starts. Use the server's next counter for conditional jumps. Preserve deterministic local scripts for ordinary frames and coalesce one-shot bursts. A stopped, missing or expired run must release its resources.
- Let vanilla carry approved physics. Sequence each mobility input and owner response. Limit speculation to a reversible render transform. See [prediction](../architecture/prediction.md) for cancellation, clipping and limitations.

### Budget

Set an initial ceiling of **4,096 encoded CRB presentation bytes per recipient per server tick**. This is an engineering budget, equivalent to 80 KiB/s when saturated at 20 TPS. Count payload bodies plus their encoded channel IDs before compression. Measure move starts, condition changes, ends, grants and one-shots. Report authoritative state, movement corrections and vanilla packets separately. Reserve room for cancellation and recovery, reduce cosmetic bursts first and report any overload. The cap is a test criterion. A passing codec fixture alone cannot prove a crowded server stays below it.

## Consequences

The server can reject inputs without rolling back damage or teleporting the local player. No release should promise identical presentation ticks under arbitrarily slow clients. Late observers need compatible scripts. Stale membership, missing entities, timeline holds, dimension changes and rapid repeats all require explicit cleanup. Revisit if telemetry shows sustained overload, a third-party replay system needs event access, or vanilla movement no longer provides a single authoritative impulse path.

## Rollback

Deploy matching client and server builds together. On regression disable visual anticipation first. To roll back the wire format, restore the matching registration, codecs and handlers on both ends. Retain the tracking and camera isolation checks. No save conversion is required.

## Evidence

- [Versioned NeoForge payload documentation](https://github.com/neoforged/Documentation/blob/main/versioned_docs/version-1.21.1/networking/payload.md) covers play direction, thread selection, size limits and packet distribution.
- [PayloadRegistrar on the 1.21.1 branch](https://github.com/neoforged/NeoForge/blob/1.21.1/src/main/java/net/neoforged/neoforge/network/registration/PayloadRegistrar.java) matched the [21.1.219 sources](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.219/neoforge-21.1.219-sources.jar) in this audit. Lines 26–55 and 120–169 show mandatory payloads and main-thread delivery by default. `PacketDistributor.java` lines 45–52 and 86–108 show direct and entity tracking sends.
- Matching patched Minecraft sources give `ChunkMap.getPlayersWatching` lines 1241–1251, `TrackedEntity.updatePlayer` lines 1326–1343 and `ServerEntity.addPairing` lines 239–245. NeoForge's own `AttachmentSync.syncEntityUpdate` lines 128–140 adds self separately. `ServerEntity.sendChanges` lines 223–225 broadcasts a marked velocity to the owner and watchers.
- [Packet contract and verification plan](../architecture/network.md) and [state lifecycle](../architecture/state.md).
