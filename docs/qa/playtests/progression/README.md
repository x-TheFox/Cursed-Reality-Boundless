# Progression playtest

NeoForge 21.1.219, Minecraft 1.21.1, Java 21, dedicated loopback server. The operator set up the Absorption kit and the level boundary. Spending and opening the screen used the normal player commands in survival.

| Steps | Observed |
|---|---|
| Give a clean Absorption kit, then run `/jjk stats` | [Level 1, Grade 4, 0/30 XP, two points, 300 CE capacity](prelevel.png) |
| Spend both via `/jjk invest endurance 2`, then try `/jjk invest strength 1` | The second purchase failed. Endurance reached two and Strength stayed at zero. |
| Set level 29 then XP 86 via `/crb stats set @s` | [Promotion and 11 points](levelup.png). The [manual](gradethree.png) shows Grade 3, 0/88 XP and 310 capacity. |
| Run `/jjk invest energy 10` then `/jjk state` | [One point left, cap 510 and energy still regenerating](checklevel.png) |

The promotion was accelerated for this boundary test. The capture covers command purchases and the manual display. Pointer interaction and audio need separate checks.

## Two profiles and respawn

After a server restart, two clients joined. With the same kit the [other player](observerstats.png) saw Level 1 and two points. The returning player still had Level 30, two Endurance, ten Energy, one point left and a cap of 510. The other player disconnected before a second setup command, so that command and a teleport had no target. The first kit grant succeeded via the server console. This run checks distinct profiles. It did not exercise concurrent spending.

With keepInventory off, immediate respawn on and a local spawn point, the returning player died to `/kill @s`. [Reopening the Stats Manual](afterdeath.png) showed the same balance. Two read-only `/clear @s crb:stats_book 0` checks, five and eight seconds after death, each logged `Found 1 matching item(s) on player Dev`. The test does not distinguish item pickup from automatic return at a nearby spawn point.
