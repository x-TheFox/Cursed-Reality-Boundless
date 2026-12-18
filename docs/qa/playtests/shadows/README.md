# Ten Shadows in a Java client

Run the 1.21.1 NeoForge client against the local dedicated server with the Megumi kit, in a clear flat area. Enable Combat Mode using grave accent. Numbers below are combat keys. The preset starts with the tame tags. Server operators can use `/crb kit give @s crb:megumi true` on an isolated test world to reset charge and cooldowns.

| Input | Observation |
|---|---|
| Page 1, 3 | Both [Divine Dogs](dogs.png) appear with distinct textures. |
| Page 1, 1 | [Rabbit Escape](swarm.png) spreads around the player. |
| Page 2, 3 | [Round Deer](deer.png) grants regeneration. |
| Page 2, 4 | [Mahoraga](general.png) appears with wheel and sword. |
| Page 2, 5 | [Agito](mergewide.png) after a fresh grant. |
| Page 2, 2 | [Elephant](elephant.png) fills the close view. |
| Page 1, 2 and 5 | [Toad](amphibian.png) and [Serpent](snake.png) use separate meshes. |

ShadowGameTests checks timing, attack, team protection within a pair, cleanup on owner removal or technique change, deer healing and replacement, and a single eight-damage Nue strike with stun. The first deer fixture used an undead husk, which cannot accept Regeneration. A cow exercises the actual healing path.

The screenshots show the Java preview. They do not verify exact Bedrock poses, subjugation, totality, alternate attacks, adaptation or special AI. Mahoraga and Agito currently use contact attacks. Summons are temporary and can disappear on chunk unload. A partially obstructed cast can produce fewer entities. Nue uses the source base health subject to the Java attribute cap.

## Packaged client and server

The first charge captures showed only cast smoke. Retested with the packaged Preview 2 JAR in each mods directory, four pinned libraries on the server and five on the client. The harness used NeoForge’s development launcher without project class or resource directories.

* [Nue](nue8.png) appears above the player eight client ticks after the key press.
* [Piercing Ox approaching](bull1.png) and [passing through the target](bull2.png) show the same charge from the side. Summon a stationary husk 12 blocks in front of the caster. Use page two, press 1, then move the camera ten blocks to one side. The stationary husk took damage and died. A server check found no husk within 25 blocks.

Together the two test setups show each of the eleven registered models. Screenshots alone do not establish the complete helper movesets.
