# Swaps and stored charge

Dedicated NeoForge 21.1.219 server, one Java client on loopback. The development harness sent the same ability packets as combat inputs. It used operator privileges to reset kits, create stationary entities, and apply test damage.

| Step | Expected and observed |
|---|---|
| [Initial position](beforeswap.png) | Todo on emerald, husk six blocks in front on gold. 1,500 CE. |
| [Grounded 1](firstclap.png) | Todo on gold. 1,480 CE. |
| [Turn and mark](marked.png) | Server selected the husk on emerald and displayed its name. |
| [Shift+1 facing a cow](swappedothers.png) | Husk moved in front, cow moved left to emerald. Todo stayed on gold. |
| [Absorption](charge8.png) | Changed to the Absorption kit and Survival, then applied eight generic damage. HUD read 8 absorbed and 300 CE. |
| [Power Punch](afterpunch.png) | Grounded 1 brought up the electrical burst and left 3 absorbed and 250 CE. |

See TechniqueGameTests for deterministic checks of both swap endpoints, immunity, obstruction, charge thresholds and the Pain Killer effect. The first damage fixture used an ordinary mob attack immediately after login, inside vanilla's 60-tick spawn protection. A controlled six points of void damage now exercises the damage event at spawn. The Survival session used ordinary damage after protection expired.
