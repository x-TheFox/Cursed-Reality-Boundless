# Profile and combat state

A server player holds a persistent `crb:sorcerer` attachment. The NBT codec on SorcererData owns its schema. Cooldowns count down in player ticks. Registration requests a copy on death, so code handling respawn sends a new snapshot and never adds the values a second time. The server overworld holds the exclusive technique claim index across dimensions.

CombatState is a separate timer record. A running MoveInstance belongs to its caster and has a finite lifetime. It cannot resume from a save. ServerEvents cancels moves on death, disconnect and dimension changes. A fresh client must start with no active playback or borrowed camera. On tracking, send current combat state and the current counter for an ongoing move.

Changing an object inside an attachment does not itself deliver a packet. Mutators mark profile changes, then CRBNetwork sends the profile to the owner. Public playback packets do not include kit inventory, progression or the private cooldown map. See [the packet contract](network.md).
