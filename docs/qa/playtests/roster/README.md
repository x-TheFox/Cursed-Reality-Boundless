# First character on a dedicated server

Use [the harness script](client.txt) on a fresh profile without operator permissions. Put the profile into survival from the console before it selects a kit. The server for these tests runs on loopback. The script sends the same chat command as the character button after inspecting the roster.

* [The picker](create.png) listed four pages and showed the selected technique's ability icons.
* [The selection](selected.png) gave the player Hakari's clothing and 3,000 CE. A second attempt with Sukuna was rejected and the player kept Love Train.
* [The ability list](gestures.png) showed the keys and base costs. The first key charged CE and began its cooldown.
* A prior Jogo run exposed 242 missing model textures. The 218 distinct sprites now have explicit atlas entries. The test checks every sprite and the shared atlas mip requirements. This first capture predates the adjustment to the 21 odd-sized icon copies.

Server GameTests also check the unique-owner collision, a persisted selection, stack size, armor registration, and every item ID in the kit files. The preview uses vanilla armor shapes. Many inventory tokens have source tooltips only.
