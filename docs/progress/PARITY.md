# Port verification ledger

A compiled timeline is evidence of extraction. A verified behavior requires a named test with an observed result. Citations below refer to Jujutsu Awakening 1.82 Modulo, both impact preferences.

| Behavior | Bedrock evidence | Java evidence | Remaining checks and differences |
|---|---|---|---|
| Static visuals and audio | Resource pack geometry, animations, sounds and particles | [Conversion report](../../architecture_and_research/catalog/conversion_report.md) | FSB fallbacks, particle materials, runtime model binding |
| Countdown scripts | Behavior functions and client animation events | 728 indexed by timelines.py | Native scripted mechanics require per-ability checks |
| Limitless charge and impact | limitless/limitless_click, limitless/limitless_moves | [Two-client capture](../qa/playtests/modulo/README.md) | Grounded Purple with one golem only. Missing costume items |
| Personal camera | Camera and screen selectors | [Viewer isolation](../qa/playtests/modulo/README.md) | Explicit grants, scene switches, teardown and load tests |
| Ability inputs | [242 resolved branches](abilities.md) | 87 groups across 17 techniques, including 17 domain gestures. AbilityBookTest checks all seven-bit inputs against each branch until a match is found | Uses item groups on paged Java keys. Falling and held jump are distinct for Dismantle. Effects and content progression still require separate verification |
| Cursed energy | scripts/index.js, scripts/traits.js, functions/energyrefill | EnergyRulesTest, AbilityGameTests | [Accounting rules and overdraw](../adr/0013-energy.md) |
| Cast and cooldown | flames/flames_click, sukuna/sukuna_click, speech/speech_click, limitless/limitless_click | [Live controls](../qa/playtests/abilities/README.md) | Opening only for the domain. These checks do not establish each hit or full target behavior |
| Domain transition and arena | [17 opening mappings](../../tools/jja/domains.py), domain_clash_main, scripts/domain_clashing.js | [Void client run and tests](../qa/playtests/domains/) | In-place field, participant camera, barrier, open entry and resistance. Partial. Five-tick hit batches, simplified sky, projection timing, chance and damage helpers. No complete courtroom trial, speech selection, adaptive damage, shikigami, dance, burnout or per-character clash choreography. |
| CE arts | ce_item, ce/simpledomain, simple_domain, ce/rctself, rct_passive | C and Shift+C with Gojo | Basic ward and regeneration. Missing katana modifiers, RCT exhaustion and instant healing. |
| Kit selection | Existing kit definitions, [ADR 15](../adr/0015-start-and-items.md) | [Survival selection](../qa/playtests/roster/), StarterGameTests | Preview choice grants full presets once. Unique claims are enforced server-side. Creation rolls and missions pending. |
| Inventory | BP/items and RP/textures/item_texture | 242 registered, 218 distinct atlas sprites, 23 equippable, 23 kit files | Original icons, names and notes. Vanilla armor mesh, incomplete tool and consumable actions. |
| Ten Shadows | shikigami1–8, 10, 11, shikigami_spawn, BP/entities | [Client and server verification](../qa/playtests/shadows/), 11 registered mobs in ten summon actions | Partial. No subjugation fights, totality, adaptation or full helper attack sets. |
| Todo | boogie1–3, select_target, swap, swap_notarget, swap_others | [Live position exchange](../qa/playtests/techniques/), TechniqueGameTests | G marks a living target. No pebble swaps, brother sequence or complete kick or feint logic. |
| Absorption | absorption/absorption and absorption1–8 | [Charge and Power Punch](../qa/playtests/techniques/), TechniqueGameTests | Whole post-mitigation damage, creative crouch, five-second decay and spending. Further grab, beam, knockback, and damage checks pending. |
| Pain Killer | small_cts/painkiller_self, painkiller_other, painkiller | TechniqueGameTests | Resistance and idle stun reduction. Manual termination and source status messaging pending. |
| Leveling and investments | add_scores, expadd, level_up, point_* and scripts/statsbook.js | [Source matrix](../qa/parity_matrix.md), [dedicated client](../qa/playtests/progression/) | XP thresholds, promotion, bonuses and point spending. Existing kit grades are preserved. Full campaign and sound checks pending. |
| Black Flash | _scores_blackflash_roll, blackflash1–4, blackflash_first | ProgressionGameTests, CombatGameTests | First XP, repeat XP and Zone timing. Scene and sound verification pending. |
