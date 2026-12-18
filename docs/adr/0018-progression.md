# 18. Progression and the Stats Manual

## Source rules

Paths refer to Modulo 1.82 BP. `functions/add_scores` initializes level 1, experience 0/30, grade 1 (Grade 4), investment 2. `menu_finalscreen` adds 30 points for Heavenly Restriction. `_scores` calls `expadd` then `level_up` once per tick. Consume the current threshold and retain overflow. Increase the next threshold by 2 and another 1 for each old-level milestone reached at 50, 100, 150, 200 and 250. Raise level by one. Grant one point, another for Prodigy, 10 CE capacity unless restricted and an extra 20 for Mechamaru. Level 30, 80, 150 and 250 promote with 10 more points each. Level 600 grants Calamity and 25 more.

`scripts/statsbook.js` and `functions/point_{strength,agility,endurance,energy}` apply per-point costs and trait caps. A normal physical cap is 50, or 100 for endurance. Mechamaru caps all physical stats at 20. Potential raises these limits by 20 percent. Energy investment adds 20 CE capacity per point, with an additional 40 for Mechamaru, and is forbidden with Heavenly Restriction. The BP uses both mechimaru and mechamaru spellings. Treat both as the same trait. `blackflash1–4` at counter 5 roll 20 to 100 XP inclusive. `blackflash_first` adds 1,000 once and checks for 45 Strength.

## Implementation choice

| Option (5 best) | Authority | Save compatibility | Multiplayer isolation | Source fidelity |
|---|---:|---:|---:|---:|
| Global scoreboard, nearest-player functions | 3 | 2 | 1 | 4 |
| Server player attachment and validated investment | 5 | 5 | 5 | 5 |

Derive the XP threshold from the level to avoid keeping two values synchronized. Preserve the higher of a granted kit grade and an earned grade. Keep existing kit starting attributes. Players without the book can use the same screen via a command. Submit the requested stat and amount through Brigadier, use the issuing player's profile, and check the available points and cap again on the server. The existing server multiplier expresses disabled XP as zero. A rollback leaves extra profile counters unused, and the optional Calamity enum value would need remapping to Special.
