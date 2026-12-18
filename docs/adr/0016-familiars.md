# 16. Ten Shadows familiars

In Modulo, a familiar_entity inherits the sorcerer's ownership, then transforms into one of the BP entities. This handoff is outside the move countdown compiler. The helper at shikigami/shikigami_spawn assigns its lifetime. The player entity's rabbitescape_spawn event creates thirty carriers.

| Choice (5 strongest) | Compatibility | Cost | Multiplayer safety | Maintenance | Visual fidelity |
|---|---:|---:|---:|---:|---:|
| Client-only models and server hit volumes | 3 | 5 | 2 | 3 | 3 |
| Registered PathfinderMob types with shared Java logic | 5 | 3 | 5 | 4 | 5 |

Use a registered mob type per appearance. Extract base attributes and tracking range from the behavior pack, register via EntityAttributeCreationEvent and play the converted geometry and animations with GeoEntityRenderer. Each cast may replace its owner's matching familiars. Resolve attacks and owner protections on the server. No persistence or chunk tickets. This avoids loading chunks to keep the swarm alive. Use vanilla navigation for ground units and swept volume checks for the two short-lived charges. Emulate helper attacks conservatively until each has a full native moveset. Combat initially targets monsters and an owner's combat targets. Avoid automatic PvP aggro. Set the navigation follow range from the behavior pack. Remove the entity types and their move hooks to roll back. No world conversion is needed.

A transient owner attachment indexes the last successful cast by species and UUID. It replaces earlier living mobs even outside the follow radius, without a world scan or retaining unloaded mobs. An obstructed cast that creates nothing leaves the previous group alive. The thirty rabbits share one search per acquisition pass. Toad follows its helper's 175 to 125 countdown for each stun. Round Deer grants vanilla regeneration to the owner and allies, excluding cursed profiles. Vanilla undead immunity remains in force. See the [client captures and test boundaries](../qa/playtests/shadows/).
