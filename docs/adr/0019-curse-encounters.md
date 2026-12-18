# 19. Ordinary curse encounters

## Scope and evidence

Modulo 1.82 defines ordinary curses under `entities/curses/`. The 25 direct XP events include a nearest-player selector, fixed or random XP, a mission function, a particle sequence and a death sound. The `minecraft:type_family` grade and the credit function sometimes differ. Preserve both. Boss functions are separate. The generator records each input path in `data/crb/curses.json`. Of these 25 entities, 22 also have a rule in `spawn_rules/`. The other three remain available for scripted summons.

| Approach (5 best) | Spawn lifecycle | Multiplayer isolation | Source traceability | Vanilla interoperability |
|---|---:|---:|---:|---:|
| Periodic command summons around every player | 2 | 2 | 3 | 1 |
| Registered monster types and biome modifiers | 5 | 5 | 5 | 5 |

## Decisions

Use NeoForge 21.1.219 spawn placements and biome modifiers. Java controls chunk ticking, the hostile mob cap, safe floors, difficulty and despawn. The Java overworld tag approximates Bedrock's monster biome filter. Keep the Deep Dark and mushroom fields free of natural curses. Map beach and soul sand valley rules separately. Weights are integers on Java. Round up and accept the fractional share during placement, so exact population distributions can differ. Repair the missing comma before `adjust_for_weather` in the two malformed brightness filters during parsing. The raw pack stays intact.

Use the BP collision box and scale the rendered model separately. Use the 64-block acquisition radius for target scans and path searches. The source declares a longer 300-block follow distance. Use native pathfinding and charge attacks. Keep friendly curses out of the target list and preserve zero attack damage on flyheads. Death XP goes to the nearest living, started, non-spectator player within the source radius, including for environmental deaths. Keep the snail exclusion for Lone Wolf. Use positional Java sound levels for source events with extreme minimum volume. Use the server XP multiplier.

Each type persists by registry ID. Keep type registrations when suppressing natural spawns, so existing saves still load. Removing the mod can remove saved mobs. Back up worlds before downgrading.

## Density and presentation adjustments

On a superflat Java test server at noon, 64 curses were tagged within 85 blocks after a 320-tick wait. Daylight-capable curses can take most of the vanilla hostile budget. The Java default stops natural placement if eight living curses are already in the surrounding box, extending one acquisition radius (64 blocks) horizontally and half a radius vertically. This is a Java balance choice, separate from the source weights. The query stops at the configured limit. Set `gameplay.localCurseLimit` to zero for vanilla population controls alone. Set `gameplay.mobEvents` to false to stop natural curse spawns. Changing these settings leaves existing mobs in place.

The server uses the Java poison cadence with a lethal final tick for Longshroom. Its icon references the vanilla poison atlas entry. The snail's missing `ds:poison_fumes` uses a vanilla particle fallback. Missing built-in movement clips use Java limb or wing rotations. Mushroom variants use a stable UUID selection. Flying pursuit uses Java flying pathfinding and a melee goal. Special scripted combat, source movement details and boss AI remain open.
