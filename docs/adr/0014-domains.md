# 14. Tracked domain arenas

Modulo's domainstart scripts switch to the domain clock and relocate participants to a high-altitude arena. The release counter starts the projection. Java has to preserve blocks, movement authority, nearby observers and PvP membership.

| Approach (5 strongest) | Compatibility | Cost | Multiplayer recovery | Maintenance | Visual range |
|---|---:|---:|---:|---:|---:|
| Temporary dimension, return tickets | 2 | 2 | 2 | 2 | 5 |
| Tracked field in the current level | 5 | 4 | 5 | 4 | 4 |

Use a transient, unsaved Entity with SynchedEntityData for the field ID and clash state. EntityType.Builder.noSave and NeoForge Entity.onRemovedFromLevel supply the lifecycle. Keep UUID membership, damage and boss events on the logical server. Use the existing move clock for openings and follow-on camera grants. Use GeckoLib 4.9.3 GeoEntityRenderer with the supplied projection plus a local mesh for the sky. No structure fills, block rollback or dimension tickets. A caster can dismiss the field. Existing terrain can occlude parts of the set. The interior is a visual illusion. Damage and containment are authoritative.

The compiler checks every domain branch against the source dispatcher, model paths and clash resistance. Locations, colors, batching and model framing are Java presentation choices. See the parity ledger for parts of the helper functions still pending. Roll back by removing the Domains.process interception, CE art dispatch and field registration together. No save migration is required.
