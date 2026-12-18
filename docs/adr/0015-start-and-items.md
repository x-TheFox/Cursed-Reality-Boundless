# 15. First character and item registration

A new player needs a usable technique before the combat controls make sense. The dedicated server has the authoritative kit definitions in KitManager, loaded by a server data listener. Selectable kits must have implemented keys and pass the same ownership checks as an operator grant.

| Choice (5 strongest) | Compatibility | Cost | Multiplayer safety | Maintenance | Fidelity |
|---|---:|---:|---:|---:|---:|
| Offline character list duplicated in the client | 3 | 5 | 2 | 2 | 3 |
| Server menu, server commands, shared ownership | 5 | 4 | 5 | 4 | 4 |
| Static Java class per item | 5 | 4 | 4 | 1 | 3 |
| Generated definitions and DeferredRegister | 5 | 5 | 4 | 5 | 4 |

Send a menu only on request. Use the same command to select by ID in chat or from the screen. Only a first choice is available to ordinary players. Existing characters and transferred claims cannot reset this entitlement. Server owners may disable self-service. Full-strength kits enable preview testing without an operator. This changes the economy until creation rolls and leveling are implemented.

Compile BP item components alongside existing RP models. Register stable IDs in the mod constructor before datapacks load. Equipment uses Java armor slots and source protection. Use the vanilla armor mesh while custom wearables are pending. Skill items delegate to the existing ability service and check the current technique. Remaining tokens carry source notes without promising implemented actions. Roll back by disabling the start setting. Removing registered item IDs would require inventory migration.
