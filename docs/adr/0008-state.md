# ADR 0008 • Keep progression on the player and claims in the world

## Status

Accepted for Minecraft 1.21.1 and NeoForge 21.1.219. The [state model](../architecture/state.md) separates implemented fields from missing source behavior. This decision keeps the existing save format.

## Context

In Heroic Productions’ JJKA 1.82 behavior pack, `functions/add_scores.mcfunction` declares 308 objectives on lines starting with `scoreboard objectives add`, with 305 distinct names. Case matters. `Move` locks input and `move` drives a timeline. `Energy` affects a private HUD, `Stun` affects visible motion, and `DashCD` constrains another input. They have different lifetimes and audiences. The port already saves a progression attachment and an overworld claim book. Migrating every save would put those records at risk.

## Options considered

Scores are engineering judgments from 1 (weak) to 5 (strong). Performance here concerns lookup and copy work. There is no measured frame rate implied by these scores.

| Option | 1.21.1 fit | Performance | Multiplayer | Maintenance | Fidelity | Deciding trade-off |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| Serializable entity attachments, transient runtime attachments and overworld SavedData | 5 | 5 | 5 | 4 | 5 | Native holder lifecycle, separate copy rules and existing save compatibility. Requires explicit replication of mutable fields. |
| One SavedData profile table indexed by UUID | 5 | 4 | 3 | 3 | 4 | Offline queries are easy. Login, eviction, death, rollbacks and stale copies need a second lifecycle. |
| Entity capability backed by a custom store | 4 | 4 | 4 | 2 | 4 | Useful when another mod needs an interface. Providers still need storage, copying and replication. |

## Decision

Keep the registered `crb:sorcerer` attachment serializable with `copyOnDeath()`. Its cooldowns use remaining online player ticks. Store each exclusive claim once in the overworld's `crb_technique_owners` SavedData. Keep move instances, per-move camera membership, input throttles and combos out of the persistent profile. Preserve the existing serialized combat timers across ordinary saves and End returns. Cancel orphaned movement and camera locks whenever their owning move disappears. Death starts fresh combat state.

The server owns every mutation with gameplay consequences. Coalesce regeneration separately from urgent profile changes. Apply derived attributes on every full profile sync, including commands and respawn. Send profile data directly to its owner and combat state to its actual observers under [ADR 0009](0009-network.md).

NeoForge's versioned documentation describes explicit packets. The installed 21.1.219 source also provides `AttachmentType.Builder.sync` and `IAttachmentHolder.syncData`. A sync handler can serve a public attachment, but changes inside a mutable value still require a signal. The pinned implementation's initial and update paths differ. An explicit owner packet makes the audience of every profile snapshot inspectable in one place.

## Consequences

- Returning from the End must avoid a second manual copy. A fresh local player needs both snapshots, even when server values are unchanged.
- Removing a move must release its input locks independently of its visual effects. Future domains need their own scoped lock ownership before adding another lock writer.
- A world save and a player save are separate writes. Recovery for offline transfers must reconcile claims against the world book before claiming exclusivity parity.
- Revisit if a public interoperability API is needed, if offline membership queries dominate, or if profile snapshots exceed the network budget. Add a read-only capability over the existing record first.

## Rollback

The attachment IDs, NBT field names and SavedData key remain stable. Revert replication and lifecycle changes together with their protocol revision. Keep world backups for tests that mutate claims. A later schema migration must read the existing format before changing any writer.

## Evidence

- [NeoForge 1.21.1 attachment documentation](https://github.com/neoforged/Documentation/blob/main/versioned_docs/version-1.21.1/datastorage/attachments.md) covers persistence, default creation and cloning. [SavedData](https://github.com/neoforged/Documentation/blob/main/versioned_docs/version-1.21.1/datastorage/saveddata.md) explains overworld placement and dirty tracking.
- [NeoForge 21.1.219 source artifact](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.219/neoforge-21.1.219-sources.jar), verified against its [published SHA-1](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.219/neoforge-21.1.219-sources.jar.sha1) `0eefeb66da85d5ced69c1d0bc86b8140ddff77c1`. Inspect `attachment/AttachmentType.java` lines 41–44, 73–85, 221–294, `AttachmentSyncHandler.java` lines 12–38 and `AttachmentSync.java` lines 85–110, 128–140 and 154–185 within `net/neoforged/neoforge`.
- The matching patched Minecraft source in the local ModDevGradle sources JAR has `ServerPlayer.changeDimension` lines 887–938, `PlayerList.respawn` lines 456–505 and `ClientPacketListener.handleRespawn` lines 1150 onward. These explain why a dimension change can keep server data and replace the local entity.
- [Attachment registrations](../../src/main/java/io/github/xthefox/crb/data/CRBAttachments.java), [profile serialization](../../src/main/java/io/github/xthefox/crb/data/SorcererData.java) and [claim ownership](../../src/main/java/io/github/xthefox/crb/progression/TechniqueOwners.java).
