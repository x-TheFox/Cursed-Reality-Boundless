# Click and stance coverage

Generated with `tools/jja/abilities.py` from JJA 1.82. Each entry has a dispatcher and a compiled countdown. Runtime tests are tracked separately in [the ledger](PARITY.md).

The seven input columns encode crouch, airborne, down, up, sprint, backward movement and holding jump. 1 means required, 0 means excluded and a dash accepts either. CE shows required and spent. CD and duration use 20 ticks per second.

## Absorption

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| absorption1 | Power Punch | `00-----` | 50 / 50 | 300 | 34 | absorption=5.. | absorption/absorption_click:1 | absorption/absorption1 |
| absorption1 | Power Counter | `10-----` | 75 / 75 | 80 | 21 | absorption=5.. | absorption/absorption_click:9 | absorption/absorption2 |
| absorption1 | Power Leap | `01-----` | 50 / 50 | 100 | 8 | absorption=5.. | absorption/absorption_click:17 | absorption/absorption3 |
| absorption1 | Deepfry | `11-----` | 200 / 200 | 300 | 36 | absorption=15.. | absorption/absorption_click:25 | absorption/absorption4 |
| absorption2 | Power Bolt | `00-----` | 100 / 100 | 200 | 31 | absorption=10.. | absorption/absorption_click:33 | absorption/absorption5 |
| absorption2 | Power Shock | `10-----` | 200 / 200 | 700 | 47 | absorption=20.. | absorption/absorption_click:41 | absorption/absorption6 |
| absorption2 | Power Wave | `01-----` | 250 / 250 | 900 | 31 | absorption=50.. | absorption/absorption_click:49 | absorption/absorption7 |
| absorption3 | Full Power Release | `00-----` | 0 / 0 | 2400 | 71 | absorption=100.. | absorption/absorption_click:57 | absorption/absorption8 |

## Boogie Woogie

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| boogie_woogie1 | Swap | `00-----` | 20 / 20 | 20 | 9 |  | boogie_woogie/boogie_woogie_click:1 | boogie_woogie/boogie1 |
| boogie_woogie1 | Swap Others | `10-----` | 20 / 20 | 30 | 9 |  | boogie_woogie/boogie_woogie_click:8 | boogie_woogie/boogie2 |
| boogie_woogie1 | Switch Kick | `01-----` | 20 / 50 | 150 | 31 |  | boogie_woogie/boogie_woogie_click:15 | boogie_woogie/boogie3 |
| boogie_woogie2 | Ask Brother | `-------` | 0 / 0 | 200 | 101 |  | boogie_woogie/boogie_woogie_click:22 | boogie_woogie/ask_brother |
| boogie_woogie3 | Brother Swap | `00-----` | 20 / 20 | 20 | 9 |  | boogie_woogie/boogie_woogie_click:28 | boogie_woogie/boogie_bc1 |
| boogie_woogie3 | Jujutsu Jumping | `10-----` | 200 / 200 | 500 | 11 |  | boogie_woogie/boogie_woogie_click:35 | boogie_woogie/boogie_bc2 |
| boogie_woogie3 | Stylistic Swap | `01-----` | 150 / 150 | 400 | 31 |  | boogie_woogie/boogie_woogie_click:42 | boogie_woogie/boogie_bc3 |
| boogie_fists | Hefty Blow | `00-----` | 0 / 0 | 250 | 31 |  | boogie_woogie/combat_click:1 | boogie_woogie/combat1 |
| boogie_fists | Agile Sweep | `10-----` | 0 / 0 | 200 | 26 |  | boogie_woogie/combat_click:6 | boogie_woogie/combat2 |
| boogie_fists | Divebomb | `01-----` | 0 / 0 | 215 | 36 |  | boogie_woogie/combat_click:11 | boogie_woogie/combat3 |
| boogie_fists | Twinstrikes | `11-----` | 0 / 0 | 250 | 31 |  | boogie_woogie/combat_click:16 | boogie_woogie/combat4 |

## Delusional

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| delusional2 | Love Tap | `00-----` | 0 / 0 | 200 | 41 |  | delusional/delusional_click:1 | delusional/ab1 |
| delusional2 | Idol's Debut | `10-----` | 0 / 0 | 240 | 41 |  | delusional/delusional_click:6 | delusional/ab2 |
| delusional2 | Hearts | `01-----` | 0 / 0 | 220 | 60 |  | delusional/delusional_click:11 | delusional/ab3 |
| delusional2 | Climax Jumping | `11-----` | 0 / 0 | 600 | 61 |  | delusional/delusional_click:16 | delusional/ab4 |

## Explosive

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| explosive1 | Palm Blast | `00-----` | 80 / 80 | 140 | 31 |  | explosive/explosive_click:1 | explosive/explosive1 |
| explosive1 | Explosive Release | `10-----` | 200 / 200 | 800 | 31 |  | explosive/explosive_click:8 | explosive/explosive2 |
| explosive2 | Explosive Spit | `00-----` | 50 / 50 | 60 | 16 |  | explosive/explosive_click:16 | explosive/explosive3 |
| explosive2 | Devastating Arrow | `10-----` | 250 / 250 | 800 | 41 |  | explosive/explosive_click:23 | explosive/explosive4 |
| explosive2 | Detonation Orb | `01-----` | 400 / 400 | 800 | 61 |  | explosive/explosive_click:30 | explosive/explosive5 |
| explosive3 | Heatwave Slash | `00-----` | 200 / 200 | 400 | 46 |  | explosive/explosive_click:38 | explosive/explosive6 |
| explosive3 | Flaming Wall | `10-----` | 200 / 200 | 350 | 31 |  | explosive/explosive_click:45 | explosive/explosive7 |

## Disaster Flames

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| flames1 | Wildfire Flames | `00-----` | 200 / 200 | 600 | 41 | !nocts | flames/flames_click:1 | flames/flames1 |
| flames1 | Wildfire Flames | `01-----` | 100 / 100 | 100 | 31 | !nocts | flames/flames_click:8 | flames/flames1b |
| flames1 | Wildfire Flames | `10-----` | 200 / 200 | 200 | 61 | !nocts | flames/flames_click:15 | flames/flames1c |
| flames1 | Wildfire Flames | `11-----` | 800 / 800 | 2400 | 152 | !nocts | flames/flames_click:22 | flames/flames1e |
| flames2 | Ember Insects | `00-----` | 100 / 100 | 600 | 11 | !nocts | flames/flames_click:29 | flames/flames2 |
| flames2 | Volcanic Geysers | `10-----` | 50 / 50 | 120 | 11 | !nocts | flames/flames_click:36 | flames/flames2b |
| flames2 | Volcanic Geysers | `01-----` | 200 / 200 | 600 | 14 | !nocts | flames/flames_click:43 | flames/flames2c |
| flames3 | Ranged Flames | `000----` | 75 / 75 | 80 | 66 | !nocts | flames/flames_click:50 | flames/flames3 |
| flames3 | Ranged Flames | `010----` | 100 / 100 | 300 | 46 | !nocts | flames/flames_click:57 | flames/flames3b |
| flames3 | Ranged Flames | `100----` | 200 / 200 | 80 | 26 | !nocts | flames/flames_click:64 | flames/flames3c |
| flames3 | Pyro Cannon | `101----` | 400 / 400 | 800 | 26 | !nocts | flames/flames_click:71 | flames/flames3d |
| flames4 | Explosive Flames | `00-----` | 125 / 125 | 80 | 21 | !nocts | flames/flames_click:78 | flames/flames4 |
| flames4 | Explosive Flames | `01-----` | 200 / 200 | 400 | 46 | !nocts | flames/flames_click:85 | flames/flames4b |
| flames4 | Explosive Flames | `10-----` | 200 / 200 | 400 | 31 | !nocts | flames/flames_click:92 | flames/flames4c |
| flames4 | Stoic Bomb | `11-----` | 800 / 800 | 2400 | 141 | !nocts | flames/flames_click:99 | flames/flames4d |
| flames5 | Molten Lava | `00-----` | 100 / 100 | 500 | 21 | !nocts | flames/flames_click:106 | flames/flames5b |
| flames5 | Molten Lava | `10-----` | 200 / 200 | 600 | 21 | !nocts | flames/flames_click:113 | flames/flames5 |
| flames5 | Molten Lava | `01-----` | 200 / 200 | 500 | 36 | !nocts | flames/flames_click:120 | flames/flames5c |
| flames5 | Molten Crush | `11-----` | 800 / 800 | 1300 | 51 | !nocts | flames/flames_click:127 | flames/flames5d |
| flames6 | Maximum Techniques | `00-----` | 500 / 500 | 750 | 81 | !nocts | flames/flames_click:134 | flames/flames6 |
| flames6 | Maximum Techniques | `01-----` | 800 / 800 | 2000 | 41 | !nocts | flames/flames_click:141 | flames/flames6b |
| flames6 | Maximum Techniques | `10-----` | 1200 / 1200 | 12000 | 321 | !nocts, !cannot | flames/flames_click:150 | flames/flames6c |
| flames7 | Coffin of the Iron Mountain | `00-----` | 800 / 800 | 12000 | 101 | !nocts | flames/flames_click:158 | flames/flames7 |

## Heavenly Restriction

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| hr1 | Liver Punch | `00-----` | 0 / 0 | 140 | 19 | strength=10.. | hr/hr_click:1 | hr/hr1 |
| hr1 | Deadly Strikes | `11-----` | 0 / 0 | 500 | 61 | agility=15.., strength=25.. | hr/hr_click:5 | hr/hr2 |
| hr1 | Vanishing Blow | `01-----` | 0 / 0 | 800 | 111 | agility=15.., strength=25.. | hr/hr_click:9 | hr/hr3 |
| hr1 | Dempsey Roll | `10-----` | 0 / 0 | 3600 | 351 | agility=15.., strength=30.. | hr/hr_click:13 | hr/hr4 |
| hr2 | Swift Counter | `00-----` | 0 / 0 | 700 | 66 | agility=10.. | hr/hr_click:18 | hr/hr5 |
| hr2 | Swift Kick | `11-----` | 0 / 0 | 400 | 41 | agility=30.., strength=20.. | hr/hr_click:22 | hr/hr6 |
| hr2 | Preys Peril | `01-----` | 0 / 0 | 800 | 61 | agility=35.., strength=20.. | hr/hr_click:26 | hr/hr7 |
| hr2 | Flashstrike | `10-----` | 0 / 0 | 800 | 91 | agility=50.., strength=20.. | hr/hr_click:30 | hr/hr8 |
| hr3 | Ground Slam | `00-----` | 0 / 0 | 450 | 17 | strength=30.. | hr/hr_click:35 | hr/hr9 |
| hr3 | Final Hunt | `01-----` | 0 / 0 | 900 | 66 | strength=40.., agility=10.. | hr/hr_click:39 | hr/hr10 |
| hr3 | Rock Kick | `10-----` | 0 / 0 | 300 | 52 | strength=40.. | hr/hr_click:43 | hr/hr11 |
| hr3 | Rubble Gatling | `11-----` | 0 / 0 | 4800 | 91 | strength=40.., agility=40.. | hr/hr_click:47 | hr/hr12 |
| hr_combat | Strength Contest | `00-----` | 0 / 0 | 250 | 26 |  | hr/hr_clickfist:1 | hr/deadly_strike |
| hr_combat | Dive Kick | `01--1--` | 0 / 0 | 300 | 23 | agility=5.., strength=5.. | hr/hr_clickfist:6 | hr/dive_kick |
| hr_combat | Bone Splitter | `10-----` | 0 / 0 | 600 | 37 | strength=10.. | hr/hr_clickfist:11 | hr/bone_splitter |

## Idle Transfiguration

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| idle_transfig1 | Soul Transfiguration | `10-----` | 300 / 300 | 100 | 21 | !nocts | idle_transfig/idle_click:66 | idle_transfig/soul_ab2 |
| idle_transfig1 | Soul Transfiguration | `01-----` | 300 / 300 | 300 | 61 | !nocts | idle_transfig/idle_click:73 | idle_transfig/soul_ab3 |
| idle_transfig2 | Trident Rush | `00-----` | 50 / 50 | 100 | 31 | !nocts, !instant_body | idle_transfig/idle_click:81 | idle_transfig/body_ab1 |
| idle_transfig2 | Spike Pierce | `01-----` | 100 / 100 | 200 | 41 | !nocts, !instant_body | idle_transfig/idle_click:88 | idle_transfig/body_ab2 |
| idle_transfig2 | Drill Breaker | `10-----` | 200 / 200 | 400 | 86 | !nocts, !instant_body | idle_transfig/idle_click:95 | idle_transfig/body_ab3 |
| idle_transfig2 | Decoy Trick | `11-----` | 300 / 300 | 400 | 101 | !nocts, !instant_body | idle_transfig/idle_click:102 | idle_transfig/body_ab5 |
| idle_transfig3 | Dual Clankers | `00-----` | 100 / 100 | 200 | 31 | !nocts, transfigured_human_count=2.. | idle_transfig/idle_click:117 | idle_transfig/human_ab1 |
| idle_transfig3 | Rifle | `10-----` | 100 / 100 | 200 | 31 | !nocts, !instant_body, transfigured_human_count=3.. | idle_transfig/idle_click:124 | idle_transfig/human_ab2 |
| idle_transfig3 | Body Repel | `01-----` | 300 / 300 | 300 | 41 | !nocts, transfigured_human_count=2.. | idle_transfig/idle_click:131 | idle_transfig/human_ab3 |
| idle_transfig3 | Body Repel | `11-----` | 500 / 500 | 800 | 61 | !nocts, transfigured_human_count=2.. | idle_transfig/idle_click:138 | idle_transfig/human_ab4 |
| idle_transfig4 | Self-Embodiment of Perfection | `00-----` | 1000 / 1000 | 12000 | 102 | !cantdomain, !instant_body | idle_transfig/idle_click:146 | idle_transfig/mahito_domain_start |
| idle_transfig4 | Self-Embodiment of Perfection | `10-----` | 500 / 500 | 12000 | 102 | !cantdomain, !instant_body | idle_transfig/idle_click:155 | idle_transfig/mahito_domain_start2 |
| idle_transfig5 | Instant Spirit Body of Distorted Killing | `-------` | 1000 / 1000 | 0 | 251 | !nocts, !instant_body, agility=50.., endurance=50.., blackflashlearn=1.. | idle_transfig/idle_click:162 | idle_transfig/instant_body_cutscene |
| idle_transfig_combat1 | Pistol Blow | `00-----` | 0 / 0 | 100 | 24 | !nocts, !instant_body | idle_transfig/idle_click:8 | idle_transfig/base_ab1 |
| idle_transfig_combat1 | Quad Stamp | `01-----` | 0 / 0 | 200 | 26 | !nocts, !instant_body | idle_transfig/idle_click:14 | idle_transfig/base_ab2 |
| idle_transfig_combat1 | Kiss | `10-----` | 0 / 0 | 300 | 16 | !nocts, !instant_body | idle_transfig/idle_click:20 | idle_transfig/base_ab3 |
| idle_transfig_combat2 | Bisection | `00-----` | 0 / 0 | 100 | 24 | !nocts, !instant_body | idle_transfig/idle_click:27 | idle_transfig/blade_ab1 |
| idle_transfig_combat2 | Beyblade | `01-----` | 0 / 0 | 200 | 24 | !nocts, !instant_body | idle_transfig/idle_click:33 | idle_transfig/blade_ab2 |
| idle_transfig_combat2 | Rushing Blade | `10-----` | 0 / 0 | 400 | 41 | !nocts | idle_transfig/idle_click:39 | idle_transfig/blade_ab3 |
| idle_transfig_combat3 | Malice | `00-----` | 0 / 0 | 100 | 31 | !nocts, !instant_body | idle_transfig/idle_click:46 | idle_transfig/heavy_ab1 |
| idle_transfig_combat3 | Brutal Force | `10-----` | 0 / 0 | 400 | 51 | !nocts, !instant_body | idle_transfig/idle_click:52 | idle_transfig/heavy_ab2 |
| idle_transfig_combat3 | Cursed Crash | `01-----` | 0 / 0 | 400 | 38 | !nocts, !instant_body | idle_transfig/idle_click:58 | idle_transfig/heavy_ab3 |
| instant_body_combat | Impale | `00-----` | 0 / 0 | 100 | 21 | !nocts, instant_body | idle_transfig/idle_click:170 | idle_transfig/instant_body/ab1 |
| instant_body_combat | Ruthless Strikes | `10-----` | 0 / 0 | 200 | 31 | !nocts, instant_body | idle_transfig/idle_click:176 | idle_transfig/instant_body/ab2 |
| instant_body_combat | Takedown | `01-----` | 0 / 0 | 500 | 51 | !nocts, instant_body | idle_transfig/idle_click:182 | idle_transfig/instant_body/ab3 |
| instant_body_combat | Truly a Curse | `11-----` | 0 / 0 | 6000 | 176 | !nocts, instant_body | idle_transfig/idle_click:188 | idle_transfig/instant_body/ab6 |

## Judgeman

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| judgeman1 | Objection | `00-----` | 100 / 100 | 300 | 16 |  | judgeman/judgeman_click:1 | judgeman/judgeman1 |
| judgeman1 | Confiscation | `10-----` | 200 / 200 | 600 | 36 |  | judgeman/judgeman_click:8 | judgeman/judgeman2 |
| judgeman1 | Judgement Zone | `01-----` | 300 / 300 | 1200 | 41 |  | judgeman/judgeman_click:15 | judgeman/judgeman3 |
| judgeman2 | Deadly Sentencing | `00-----` | 800 / 800 | 12000 | 102 | !cantdomain | judgeman/judgeman_click:22 | judgeman/deadlysentencing_start |
| gavel1 | Heavy Smack | `00--0--` | 40 / 40 | 140 | 21 |  | judgeman/gavel_clicks:1 | judgeman/gavel1_ab1 |
| gavel1 | Gavel Throw | `10-----` | 40 / 40 | 120 | 26 |  | judgeman/gavel_clicks:8 | judgeman/gavel1_ab2 |
| gavel1 | Judgement Strike | `00--1--` | 200 / 200 | 1200 | 106 |  | judgeman/gavel_clicks:15 | judgeman/gavel1_ab4 |
| gavel2 | 360 Sweep | `00--0--` | 40 / 40 | 160 | 21 |  | judgeman/gavel_clicks:23 | judgeman/gavel2_ab1 |
| gavel2 | Spin Feint | `10--0--` | 40 / 40 | 140 | 21 |  | judgeman/gavel_clicks:30 | judgeman/gavel2_ab2 |
| gavel2 | Cyclone Crush | `01--0--` | 80 / 80 | 220 | 51 |  | judgeman/gavel_clicks:37 | judgeman/gavel2_ab3 |
| gavel2 | Rising Strike | `00--1--` | 200 / 200 | 1200 | 101 |  | judgeman/gavel_clicks:44 | judgeman/gavel2_ab4 |
| gavel3 | Thousand Ton Blow | `00--0--` | 40 / 40 | 240 | 36 |  | judgeman/gavel_clicks:52 | judgeman/gavel3_ab1 |
| gavel3 | Heavy Combo | `10--0--` | 40 / 40 | 300 | 45 |  | judgeman/gavel_clicks:59 | judgeman/gavel3_ab2 |
| gavel3 | Ground Slam | `01--0--` | 80 / 80 | 240 | 36 |  | judgeman/gavel_clicks:66 | judgeman/gavel3_ab3 |
| gavel3 | Big Bonk | `-1--1--` | 200 / 200 | 1200 | 81 |  | judgeman/gavel_clicks:73 | judgeman/gavel3_ab4 |

## Mythical Beast Amber

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| lightning1 | Lightning Palm | `00-----` | 70 / 70 | 140 | 21 | !nocts, !domainamplification | kashimo/lightning_click:1 | kashimo/lightning1a |
| lightning1 | Bolt Barrage | `10-----` | 200 / 200 | 800 | 82 | !nocts, !domainamplification | kashimo/lightning_click:8 | kashimo/lightning1b |
| lightning1 | Speedblitz | `01-----` | 150 / 150 | 350 | 41 | !nocts, !domainamplification | kashimo/lightning_click:15 | kashimo/lightning1c |
| lightning2 | Lightning attack | `00-----` | 75 / 75 | 40 | 21 | !nocts, !domainamplification | kashimo/lightning_click:23 | kashimo/lightning1r |
| lightning2 | Lightning attack | `10-----` | 120 / 120 | 160 | 36 | !nocts, !domainamplification | kashimo/lightning_click:30 | kashimo/lightning2r |
| lightning2 | Lightning attack | `01-----` | 200 / 200 | 340 | 81 | !nocts, !domainamplification | kashimo/lightning_click:37 | kashimo/lightning3r |
| lightning2 | Lightning attack | `11-----` | 600 / 600 | 700 | 91 | !nocts, !domainamplification | kashimo/lightning_click:44 | kashimo/lightning4r |
| lightning3 | Lightning Cloak | `00-----` | 200 / 200 | 1200 | 72 | !nocts, !domainamplification | kashimo/lightning_click:52 | kashimo/lightning2 |
| lightning4 | Mythical Beast Amber | `00-----` | 750 / 750 | 24000 | 131 | !nocts, !domainamplification | kashimo/lightning_click:60 | kashimo/beast_awaken |
| lightning5 | Cyclone Blitz | `00-----` | 100 / 100 | 200 | 41 | !nocts, !domainamplification | kashimo/lightning_click:68 | kashimo/lightning_am1 |
| lightning5 | Rising Thunder | `10-----` | 250 / 250 | 200 | 81 | !nocts, !domainamplification | kashimo/lightning_click:75 | kashimo/lightning_am2 |
| lightning5 | Thunderclap | `01-----` | 300 / 300 | 600 | 106 | !nocts, !domainamplification | kashimo/lightning_click:82 | kashimo/lightning_am3 |
| lightning6 | Energy Wave | `00-----` | 100 / 100 | 400 | 21 | !nocts, !domainamplification | kashimo/lightning_click:90 | kashimo/lightning_am4 |
| lightning6 | Electro-Magnetic Hellfire | `01-----` | 200 / 200 | 600 | 121 | !nocts, !domainamplification, mythicalbeastamber | kashimo/lightning_click:98 | kashimo/lightning_am5 |
| lightning6 | Electro-Magnetic Thunder Cannon | `10-----` | 350 / 350 | 12000 | 201 | !nocts, !domainamplification, mythicalbeastamber | kashimo/lightning_click:106 | kashimo/lightning_am6 |
| lightning7 | Domain Expansion | `00-----` | 800 / 800 | 12000 | 101 | !nocts, !domainamplification | kashimo/lightning_click:114 | kashimo/lightning6 |

## Light

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| light1 | Beam of Light | `00-----` | 100 / 100 | 40 | 21 | !nocts | light/light_click:54 | light/light1 |
| light1 | Glimmering Shower | `01-----` | 200 / 200 | 200 | 26 | !nocts | light/light_click:64 | light/light2 |
| light1 | Rapid-Fire | `10-----` | 300 / 300 | 300 | 31 | !nocts | light/light_click:73 | light/light3 |
| light1 | Web of Desolation | `11-----` | 800 / 800 | 800 | 51 | !nocts | light/light_click:83 | light/light5 |
| light2 | Solidifed Light | `00-----` | 100 / 100 | 80 | 21 | !nocts | light/light_click:97 | light/light6 |
| light2 | Solidifed Light | `10-----` | 200 / 200 | 300 | 21 | !nocts | light/light_click:106 | light/light7 |
| light2 | Solidifed Light | `01-----` | 600 / 600 | 600 | 21 | !nocts | light/light_click:115 | light/light8 |
| light3 | Lightspeed Kick | `00-----` | 1000 / 1000 | 2400 | 111 | !nocts, !burnt_leg, !cannot | light/light_click:132 | light/lightspeed1 |
| light3 | Lightspeed Dance | `10-----` | 1000 / 2000 | 3400 | 101 | !nocts, !burnt_leg, !cannot | light/light_click:141 | light/lightspeed2 |
| light4 | Seeking Shadows | `00-----` | 700 / 700 | 2400 | 61 | !nocts, !domainactive, !cannot | light/light_click:156 | light/darkness1 |
| light4 | Total Eclipse | `10-----` | 2000 / 2000 | 2400 | 201 | !nocts, !domainactive, !cannot | light/light_click:165 | light/darkness2 |
| light5 | Inverse Crossing | `00-----` | 1000 / 1000 | 12000 | 102 | !nocts, !cantdomain | light/light_click:183 | light/light_domain_start |
| light_fists | Divine Implosion | `00-----` | 100 / 100 | 200 | 26 | !nocts | light/light_click:5 | light/divine_implosion |
| light_fists | Blinding Light | `01-----` | 200 / 200 | 400 | 101 | !nocts | light/light_click:15 | light/blinding_light |
| light_fists | Radiant Nyoibo | `10-----` | 300 / 300 | 200 | 71 | !nocts | light/light_click:25 | light/radiant_nyoibo |

## Limitless

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| limitless1 | Infinity | `00-----` | 50 / 50 | 1200 | 15 |  | limitless/limitless_click:2 | limitless/limitless1 |
| limitless1 | Infinite Pressure | `1------` | 60 / 60 | 500 | 81 |  | limitless/limitless_click:10 | limitless/limitless1b |
| limitless1 | Infinity: Levitation | `01-----` | 50 / 50 | 0 | 15 | !nocts | limitless/limitless_click:18 | limitless/limitless1c |
| limitless2 | Lapse Blue | `00-----` | 50 / 50 | 250 | 15 |  | limitless/limitless_click:24 | limitless/limitless2 |
| limitless2 | Lapse Blue | `01-----` | 50 / 50 | 240 | 21 |  | limitless/limitless_click:32 | limitless/limitless2c |
| limitless2 | Maximum Output: Blue | `1-1----` | 250 / 250 | 400 | 141 |  | limitless/limitless_click:41 | limitless/limitless2b |
| limitless2 | Enchanted Lapse Blue | `1-0----` | 300 / 300 | 500 | 66 | sixeyes | limitless/limitless_click:50 | limitless/limitless2e |
| limitless3 | Reversal Red | `000----` | 30 / 30 | 300 | 41 |  | limitless/limitless_click:60 | limitless/limitless3 |
| limitless3 | Reversal Red | `0-1----` | 15 / 15 | 80 | 16 |  | limitless/limitless_click:68 | limitless/limitless3b |
| limitless3 | Maximum Output: Red | `010----` | 200 / 200 | 500 | 51 |  | limitless/limitless_click:76 | limitless/limitless3c |
| limitless3 | Enchanted Reversal Red | `1------` | 300 / 300 | 500 | 66 | sixeyes | limitless/limitless_click:84 | limitless/limitless3e |
| limitless4 | Spatial Blitz | `00-----` | 45 / 45 | 80 | 16 |  | limitless/limitless_click:94 | limitless/limitless4 |
| limitless4 | Spatial Burst | `10-----` | 100 / 100 | 600 | 15 |  | limitless/limitless_click:102 | limitless/limitless4b |
| limitless4 | Spatial Warp | `01-----` | 100 / 100 | 250 | 36 |  | limitless/limitless_click:111 | limitless/limitless4c |
| limitless5 | Hollow Purple | `0-0----` | 80 / 80 | 800 | 101 |  | limitless/limitless_click:120 | limitless/limitless5 |
| limitless5 | Hollow Purple: Incantation | `1--0---` | 150 / 150 | 2400 | 481 |  | limitless/limitless_click:129 | limitless/limitless5b |
| limitless5 | 200% Hollow Purple | `0-1----` | 3500 / 3500 | 6000 | 321 |  | limitless/limitless_click:137 | limitless/limitless5c |
| limitless5 | Hollow Purple: Limitless | `1--1---` | 7500 / 7500 | 32000 | 481 |  | limitless/limitless_click:146 | limitless/limitless5d |
| limitless6 | Unlimited Void | `00-----` | 800 / 800 | 12000 | 102 | !cantdomain | limitless/limitless_click:158 | limitless/limitless6 |
| limitless6 | Unlimited Void | `10-----` | 800 / 800 | 12000 | 102 | !cantdomain | limitless/limitless_click:166 | limitless/limitless6a |
| limitless6 | Unlimited Void | `01-----` | 300 / 300 | 7200 | 101 | !cantdomain | limitless/limitless_click:174 | limitless/limitless6b |

## Love Train

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| lovetrain1 | Shutter Doors | `00-----` | 50 / 50 | 140 | 21 |  | lovetrain/lovetrain_click:1 | lovetrain/lovetrain1 |
| lovetrain1 | Shutter Doors | `01-----` | 120 / 120 | 400 | 21 |  | lovetrain/lovetrain_click:8 | lovetrain/lovetrain1b |
| lovetrain1 | Shutter Doors | `10-----` | 100 / 100 | 200 | 21 |  | lovetrain/lovetrain_click:15 | lovetrain/lovetrain1c |
| lovetrain2 | Pachinko Balls | `00-----` | 100 / 100 | 220 | 36 |  | lovetrain/lovetrain_click:23 | lovetrain/lovetrain2 |
| lovetrain2 | Pachinko Balls | `01-----` | 120 / 120 | 250 | 21 |  | lovetrain/lovetrain_click:30 | lovetrain/lovetrain2b |
| lovetrain2 | Pachinko Balls | `10-----` | 300 / 300 | 400 | 36 |  | lovetrain/lovetrain_click:37 | lovetrain/lovetrain2c |
| lovetrain3 | Slot Slam | `00-----` | 250 / 250 | 400 | 21 |  | lovetrain/lovetrain_click:45 | lovetrain/lovetrain3 |
| lovetrain3 | Slot Slam | `10-----` | 150 / 150 | 400 | 31 |  | lovetrain/lovetrain_click:52 | lovetrain/lovetrain3b |
| lovetrain4 | Cargo Haul | `00-----` | 200 / 200 | 500 | 37 |  | lovetrain/lovetrain_click:60 | lovetrain/lovetrain4 |
| lovetrain5 | Idle Death Gamble | `00-----` | 800 / 800 | 4000 | 101 |  | lovetrain/lovetrain_click:68 | lovetrain/idledeathgamble |
| lovetrain_fists | Lucky Fist | `00-----` | 50 / 50 | 200 | 31 |  | lovetrain/lovetrain_clickfist:1 | lovetrain/lucky_fist |
| lovetrain_fists | Fever Combo | `10-----` | 80 / 80 | 600 | 111 |  | lovetrain/lovetrain_clickfist:8 | lovetrain/fever_combo |
| lovetrain_fists | Devastating Blow | `01--1--` | 200 / 200 | 400 | 25 |  | lovetrain/lovetrain_clicks:8 | lovetrain/devastating_blow |

## Ten Shadows

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| shikigami1 | Rabbit Shikigami | `0------` | 100 / 100 | 6000 | 40 | !rabbit_tame | shikigami/shikigami_click:1 | shikigami/shikigami1_fight |
| shikigami1 | Rabbit Shikigami | `0------` | 100 / 100 | 2600 | 40 | rabbit_tame | shikigami/shikigami_click:8 | shikigami/shikigami1 |
| shikigami2 | Toad Shikigami | `0------` | 80 / 80 | 6000 | 40 | !toad_tame | shikigami/shikigami_click:16 | shikigami/shikigami2_fight |
| shikigami2 | Toad Shikigami | `0------` | 80 / 80 | 700 | 40 | toad_tame | shikigami/shikigami_click:23 | shikigami/shikigami2 |
| shikigami2 | Toad Shikigami | `1------` | 20 / 20 | 60 | 22 | toad_tame | shikigami/shikigami_click:30 | shikigami/shikigami2b |
| shikigami3 | Divine Dogs Shikigami | `0------` | 120 / 120 | 6000 | 40 | !dog_tame | shikigami/shikigami_click:38 | shikigami/shikigami3_fight |
| shikigami3 | Divine Dogs Shikigami | `0------` | 120 / 120 | 2400 | 40 | dog_tame | shikigami/shikigami_click:45 | shikigami/shikigami3 |
| shikigami4 | Nue Shikigami | `0------` | 60 / 60 | 6000 | 41 | !nue_tame | shikigami/shikigami_click:53 | shikigami/shikigami4_fight |
| shikigami4 | Nue Shikigami | `0------` | 60 / 60 | 200 | 21 | nue_tame | shikigami/shikigami_click:60 | shikigami/shikigami4 |
| shikigami4 | Nue Shikigami | `1------` | 120 / 120 | 300 | 21 | nue_tame | shikigami/shikigami_click:67 | shikigami/shikigami4b |
| shikigami5 | Great Serpent Shikigami | `0------` | 120 / 120 | 6000 | 41 | !serpent_tame | shikigami/shikigami_click:75 | shikigami/shikigami5_fight |
| shikigami5 | Great Serpent Shikigami | `0------` | 120 / 120 | 2500 | 41 | serpent_tame | shikigami/shikigami_click:82 | shikigami/shikigami5 |
| shikigami5 | Great Serpent Shikigami | `1------` | 70 / 70 | 600 | 21 | serpent_tame | shikigami/shikigami_click:89 | shikigami/shikigami5b |
| shikigami6 | Piercing Ox Shikigami | `0------` | 140 / 140 | 6000 | 40 | !ox_tame | shikigami/shikigami_click:97 | shikigami/shikigami6_fight |
| shikigami6 | Piercing Ox Shikigami | `0------` | 140 / 140 | 500 | 31 | ox_tame | shikigami/shikigami_click:104 | shikigami/shikigami6 |
| shikigami7 | Max Elephant Shikigami | `0------` | 325 / 325 | 6000 | 40 | !elephant_tame | shikigami/shikigami_click:112 | shikigami/shikigami7_fight |
| shikigami7 | Max Elephant Shikigami | `00-----` | 325 / 325 | 6000 | 40 | elephant_tame | shikigami/shikigami_click:119 | shikigami/shikigami7 |
| shikigami7 | Max Elephant Shikigami | `-1-----` | 150 / 150 | 500 | 41 | elephant_tame | shikigami/shikigami_click:126 | shikigami/shikigami7b |
| shikigami7 | Max Elephant Shikigami | `1------` | 250 / 250 | 300 | 40 | elephant_tame | shikigami/shikigami_click:133 | shikigami/shikigami7c |
| shikigami8 | Round Deer Shikigami | `0------` | 500 / 500 | 6000 | 40 | !deer_tame | shikigami/shikigami_click:141 | shikigami/shikigami8_fight |
| shikigami8 | Round Deer Shikigami | `00-----` | 500 / 500 | 3200 | 40 | deer_tame | shikigami/shikigami_click:148 | shikigami/shikigami8 |
| shikigami10 | Divine General Mahoraga | `0------` | 750 / 750 | 12000 | 706 | !mahoraga_tame | shikigami/shikigami_click:164 | shikigami/shikigami10_fight |
| shikigami10 | Divine General Mahoraga | `0------` | 750 / 750 | 12000 | 41 | mahoraga_tame | shikigami/shikigami_click:171 | shikigami/shikigami10 |
| shikigami10 | Divine General Mahoraga | `1------` | 200 / 200 | 260 | 41 | mahoraga_tame | shikigami/shikigami_click:178 | shikigami/shikigami10b |
| shikigami11 | Merged Beast: Agito | `0------` | 600 / 600 | 7200 | 41 | deer_tame, nue_tame, serpent_tame | shikigami/shikigami_click:156 | shikigami/shikigami11 |
| shikigami12 | Chimera Shadow Garden | `0------` | 500 / 500 | 10000 | 102 | !cantdomain | shikigami/shikigami_click:186 | shikigami/shikigami12 |
| shikigami12 | Chimera Shadow Garden | `1------` | 800 / 800 | 14000 | 102 | !cantdomain | shikigami/shikigami_click:197 | shikigami/shikigami12b |

## Cursed Speech

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| speech1 | Don't Move | `00-----` | 75 / 75 | 400 | 31 |  | speech/speech_click:1 | speech/ab1 |
| speech1 | Run Away | `01-----` | 75 / 75 | 400 | 31 |  | speech/speech_click:8 | speech/ab2 |
| speech1 | Return | `10-----` | 150 / 150 | 400 | 31 |  | speech/speech_click:15 | speech/ab3 |
| speech1 | Sleep | `11-----` | 200 / 200 | 400 | 51 |  | speech/speech_click:22 | speech/ab4 |
| speech4 | Sh*t Yourself | `-------` | 5000 / 5000 | 600 | 56 |  | speech/speech_click:57 | speech/ab11 |
| speech2 | Break | `00-----` | 75 / 75 | 100 | 26 |  | speech/speech_click:29 | speech/ab6 |
| speech2 | Blast Away | `01-----` | 150 / 150 | 400 | 51 |  | speech/speech_click:36 | speech/ab7 |
| speech2 | Get Crushed | `10-----` | 200 / 200 | 600 | 31 |  | speech/speech_click:43 | speech/ab8 |
| speech2 | Plummet | `11-----` | 500 / 500 | 600 | 71 |  | speech/speech_click:50 | speech/ab9 |
| speech3 | Resonant Chamber | `00-----` | 1000 / 1000 | 12000 | 102 | !cantdomain | speech/speech_click:64 | speech/speech_domain_start |

## Shrine

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| sukuna1 | Dismantle | `000----` | 50 / 50 | 50 | 11 | !nocts | sukuna/sukuna_click:3 | sukuna/attacks/dismantles/ab1 |
| sukuna1 | Dismantle | `011---0` | 50 / 50 | 480 | 66 | !nocts | sukuna/sukuna_click:11 | sukuna/attacks/dismantles/ab1b |
| sukuna1 | Dissect | `01--001` | 75 / 75 | 150 | 36 | !nocts | sukuna/sukuna_click:19 | sukuna/attacks/dismantles/ab1d |
| sukuna1 | Dissect | `01--011` | 75 / 75 | 150 | 41 | !nocts | sukuna/sukuna_click:27 | sukuna/attacks/dismantles/ab1e |
| sukuna1 | Rapid Dismantle | `10-----` | 200 / 200 | 800 | 31 | !nocts | sukuna/sukuna_click:35 | sukuna/attacks/dismantles/ab2 |
| sukuna1 | Rapid Dismantle | `11----0` | 200 / 200 | 200 | 13 | !nocts | sukuna/sukuna_click:43 | sukuna/attacks/dismantles/ab2b |
| sukuna1 | Heavy Dismantle | `010-1-1` | 200 / 200 | 1200 | 31 | !nocts | sukuna/sukuna_click:51 | sukuna/attacks/dismantles/ab2d |
| sukuna1 | Heavy Dismantle | `011-1-1` | 200 / 200 | 1200 | 66 | !nocts | sukuna/sukuna_click:59 | sukuna/attacks/dismantles/ab2e |
| sukuna1 | Maximum Output Dismantle | `11----1` | 500 / 500 | 800 | 66 | !nocts, finger=10.. | sukuna/sukuna_click:68 | sukuna/attacks/dismantles/maximum_output_charge |
| sukuna2 | Cleave | `000----` | 30 / 30 | 30 | 11 | !nocts | sukuna/sukuna_click:76 | sukuna/attacks/cleaves/cleave |
| sukuna2 | Cleave | `001----` | 30 / 30 | 100 | 16 | !nocts | sukuna/sukuna_click:83 | sukuna/attacks/cleaves/cleave_counter |
| sukuna2 | Cleave | `01-----` | 100 / 100 | 100 | 26 | !nocts | sukuna/sukuna_click:90 | sukuna/attacks/cleaves/layered_cleave |
| sukuna2 | Spiderweb Cleave | `10-----` | 100 / 100 | 600 | 41 | !nocts | sukuna/sukuna_click:97 | sukuna/attacks/cleaves/spiderweb |
| sukuna2 | Maximum Output Cleave | `11-----` | 500 / 500 | 800 | 66 | !nocts, finger=10.. | sukuna/sukuna_click:106 | sukuna/attacks/cleaves/maximum_output_charge |
| sukuna3 | Malevolent Shrine | `00-----` | 500 / 500 | 12000 | 121 | !nocts, health_percent=16.. | sukuna/sukuna_click:113 | sukuna/attacks/domains/shrine/start |
| sukuna3 | Malevolent Kitchen | `10-----` | 2500 / 2500 | 16000 | 121 | !nocts, finger=15.., health_percent=16.. | sukuna/sukuna_click:121 | sukuna/attacks/domains/kitchen/start |
| sukuna3 | Incomplete Shrine | `01-----` | 1500 / 1500 | 32000 | 121 | !nocts, health_percent=1..25, body_transformation=1..4 | sukuna/sukuna_click:129 | sukuna/attacks/domains/incomplete/start |
| sukuna4 | Divine Flames | `00-----` | 1000 / 1000 | 8000 | 56 | !nocts, fugaready, finger=15.. | sukuna/sukuna_click:146 | sukuna/attacks/fuga/divine_flames |
| sukuna5 | World Cutting Slash | `00-----` | 200 / 200 | 40 | 21 | !nocts | sukuna/sukuna_click:154 | sukuna/attacks/worldslash/chant |
| sukuna5 | World Cutting Slash | `10-----` | 3333 / 3333 | 7200 | 136 | !nocts, calamity | sukuna/sukuna_click:161 | sukuna/attacks/worldslash/world_slash1 |
| sukuna5 | World Cutting Slash | `01-----` | 3333 / 3333 | 7200 | 136 | !nocts, calamity | sukuna/sukuna_click:168 | sukuna/attacks/worldslash/world_slash2 |
| heian_transformation | Heian Awakening | `-------` | 0 / 0 | 0 | 701 | !nocts, sukunacursedtool, !heian_era, finger=20.., endurance=50.. | sukuna/sukuna_click:176 | sukuna/heian_awakening |

## Soul Shrine

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| soul_shrine1 | Soul Dismantle | `00-----` | 75 / 75 | 200 | 26 | !nocts | yuji/use_attack:3 | yuji/soul_ab1 |
| soul_shrine1 | Ankle Dismantler | `10-----` | 75 / 75 | 200 | 16 | !nocts | yuji/use_attack:13 | yuji/soul_ab2 |
| soul_shrine1 | Severing Blitz | `01-----` | 400 / 400 | 900 | 21 | !nocts | yuji/use_attack:22 | yuji/soul_ab3 |
| soul_shrine1 | Fracture Flash | `11-----` | 600 / 600 | 2000 | 31 | !nocts | yuji/use_attack:31 | yuji/soul_ab5 |
| yuji_blood_manipulation | Crimson Pursuit | `11-----` | 1000 / 1000 | 1000 | 91 | !nocts | yuji/use_attack:71 | yuji/blood/blood5 |
| soul_dismantle | D I S M A N T L E | `11-----` | 1000 / 1000 | 1200 | 91 | !nocts | yuji/use_attack:90 | yuji/modulo/soul_dismantle5 |
| soul_shrine2 | Soul Shrine | `00-----` | 500 / 500 | 12000 | 101 | !nocts | yuji/use_attack:54 | yuji/yuji_domain_start |

## Pain Killer

| Item | Move | Input | CE | CD | Duration | Conditions | Source | Function |
|---|---|---|---|---|---|---|---|---|
| painkiller1 | Self - Apply | `0------` | 50 / 50 | 300 | 21 | !nocts, !domainamplification, !painkiller=1.. | small_cts/painkiller_use:1 | small_cts/painkiller_self |
| painkiller1 | Other - Apply | `1------` | 100 / 100 | 300 | 21 | !nocts, !domainamplification | small_cts/painkiller_use:8 | small_cts/painkiller_other |
