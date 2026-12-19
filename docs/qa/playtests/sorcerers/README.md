# Sorcerer NPCs and a curse-side phone call

Dedicated loopback NeoForge 21.1.219 server, Minecraft 1.21.1 Java 21, one client, flat overworld, daytime, spawning disabled during the captures. These checks used the development classes before the Preview 4 metadata and handshake bump.

* [Male forms and faceless](men.png) and [female forms](women.png) show ordinary, Grade 2 and Grade 1 in that order, with faceless at far right in the first lineup. Summoned with AI disabled. Skin, eyes, hair and uniforms render in the same frame. The first attempt caught terrain loading. Repeated from a fixed position with the chunks loaded.
* [Initial positions](walk.png), [pursuit](duel.png) and [damage](attack.png) show a Grade 2 sorcerer approaching a stationary Brute six blocks away and damaging it. No player attack. These captures verify one target and melee contact. Detailed animation timing, reciprocal combat and natural spawn distribution need further tests.
* Used an operator kit reset to select Jogo, switched to survival and used a Missions Phone. The server assigned [five villagers for 50 XP](watchercall.png). Killed one ordinary male sorcerer and one villager at 25 and 15 blocks respectively. A second call displayed [one of five](watcherprogress.png). This checks assignment and progress. SorcererGameTests covers completion and guards against cross-credit. The test supplied the phone directly.

Regenerated both source tables and the biome modifier. All three SHA-256 digests stayed unchanged. The development build passed 61 JUnit and 46 required GameTests.
