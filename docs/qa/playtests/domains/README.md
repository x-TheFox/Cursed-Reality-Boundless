# Domain field smoke test

Run the dedicated dev server on a flat world with a creative operator. Use the [client script](client.txt) with the development harness. Key 8 in this harness sends CE art input 7 (the C binding). The Gojo loadout has both CE skills unlocked.

The first client pass showed the [active field](void199.png), [manual dismissal](voidexit.png) and [Simple Domain](ward.png). The blue sky and timer disappeared when key 6 was pressed again. The player remained at the original world position and could cast again. The two garment IDs were absent at this point. These captures predate additional sky and floor geometry. This run did not measure healing or protection.

Server tests separately exercise a brief Void against Infinity and Heavenly Restriction, check a sentinel block and verify scene cancellation, forfeit, resumption and final teardown in a clash. Further playtests must exercise all variants with two survival players, enter and exit open fields, kill either caster mid-intro, switch dimensions and restart while inside. Check for a stale timer, HUD lock, displaced blocks or lost inventory.

A second dedicated run captured the [finished sky](celestial.png) and [dismissal](released.png). Use [sky.txt](sky.txt). Gojo's gear appeared in the hotbar. Reassigning to Sukuna revealed a separate missing health refill when applying kits. See the defect log.

After the health fix, the [Shrine script](shrine.txt) activated [Malevolent Shrine](altar.png) with Heian Sukuna. CE dropped from 12,000 to 11,500. [Dismissal](clearaltar.png) removed the model, sky and boss bar. The dedicated server reported one movement warning on the scripted 35-block setup teleport before the cast.
