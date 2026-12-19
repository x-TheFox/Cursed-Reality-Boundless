# Cursed Reality · project state

The supplied Heroic Productions **Modulo Update Part 1 (JJKA 1.82)** supersedes the Domain Update inventory. The historical plan and six original research documents describe a previous pack. Treat verified behavior, generated records and runnable tests as evidence. Asset counts alone establish no gameplay parity.

## Starting point

* The checkout at `b7b42315e4e04851ec62d74e162a2f298a9fa941` matches upstream main. A prior local README edit and split pack archives were present. Keep source packs read-only and outside the published mod.
* JDK 21.0.13.1 Temurin, Gradle 8.14.3, ModDevGradle 2.0.148, NeoForge 21.1.219, Minecraft 1.21.1, Git 2.56.1, GitHub CLI 2.46.0. Use the connected account for GitHub operations. Credentials do not belong in project files.
* Local build command `./gradlew build` on Java 21. Run with `--offline` only after priming all caches. For source regeneration set `JJA_ROOT` to the common parent of `Behaviour/JujutsuAwa` and `Resource/JujutsuAwa`. No Bedrock installation or raw pack is required to play the Java mod.

## Verification gates

| Phase | Evidence required | State at intake |
|---|---|---|
| 0 | Local and CI builds, inputs and version inventory | Local test pass, remote checks pending |
| 1 | Current pack audit, characters, divergence and sources | 1.82 refresh in progress |
| 2 | Decisions and launch / stress evidence | Existing libraries require validation |
| 3 | State, simulation, camera, network, storage, multiplayer | Existing implementation incomplete |
| 4 | Full port and reproducible baseline | Incomplete. Only Limitless has a technique initializer |
| 5 | Cinematics, ergonomics and canonical extensions | Prior Java extensions exist, need separate verification |
| 6 | Continuous builds, reviewed PRs and versioned releases | Verification workflow prepared |

A phase remains open until its evidence is recorded. Do not cut parity or elevation release tags while their gates remain open.

## Worklog · UTC

* 2026-12-16 11:40 · Resumed the existing checkout on `chore/modulo-verification`. All three supplied ZIP archives passed CRC checks. Independent census counted 3,098 behavior and 7,204 resource files. [Attribution and digests](docs/ATTRIBUTION.md).
* 11:40–11:42 · Dispatched 1-A inventory, systems and character extraction, 1-C canon comparison, 2-A ecosystem verification, 2-B presentation and camera, 3-A state and sync, 1-B / 4-A asset converter review. Source of truth is 1.82, both impact preferences. All reports require audit before integration.
* 11:42 · Full baseline rebuild passed locally in 2m06s, 51 JUnit and 15 required server GameTests. [Initial checks](docs/qa/playtests/intake.md). Existing gameplay differs from documented targets. Prioritize playable kits and server authority.
* 11:43 · Rechecked the 1.82 `scripts/traits.js` global 5% Six Eyes net spend, `tick.json` four drivers and manifest API versions. Started scripted dedicated server and graphical client baseline. Set up CI on pushes and pull requests.
* 23:47 · Resumed solo at the owner's direction. No agents running. Earlier specialist drafts are inputs for independent review. CI [push](https://github.com/x-TheFox/Cursed-Reality-Boundless/actions/runs/49788960039) and [pull request](https://github.com/x-TheFox/Cursed-Reality-Boundless/actions/runs/49789037436) passed. Reviewed and merged [#13](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/13) as d50f8e7. Working branch `feat/modulo-engine`.
* 23:49 · Staged converter run, 728 countdown programs. Chose static conversion plus native mechanics in ADRs 0010–0011. Prior GUI harness had attempted IPv6 while server used IPv4. Use 127.0.0.1 on both sides.
* 23:55 · Updated art and countdown catalogs from Modulo. Reproduced two dynamic flipbook parse errors. Molang vector fix and burst guards passed the second full build, 52 unit tests and 15 server tests.
* 2026-12-17 00:01 · [Two clients on a dedicated server](docs/qa/playtests/modulo/README.md) verified a Purple cast, observer view, target death and ordinary disconnect. Protocol 2 binds transient effects to one run. Next priority is activation coverage and the reported missing kit items.
* 00:04 · [#14](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/14) merged as e721241 after both builds and security checks passed. GitHub's diff exceeded its 300-file limit. Reviewed locally against main. Began feat/techniques.
* 00:10 · Joined click selectors, held-item filters and countdown dispatcher branches for 17 techniques. Found 58 incorrect fallback starts. Regenerated in staging and verified only the start field changed in those scripts. Replaced inherited energy assumptions with Modulo accounting.
* 00:13–00:20 · [Two-client ability run](docs/qa/playtests/abilities/README.md). Fixed the test user's negated tag logic, personal effect scope, speech cancel sentinel and camera-facing particle orientation. [Ability coverage](docs/progress/abilities.md) separates input reachability from survival and hit verification.
* 00:21 · Final offline build passed 55 unit tests and 19 required GameTests. Both live clients completed and disconnected. Single-client lettering rerun confirmed the corrected orientation.
* 17:04 · Resumed [#15](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/15). Its push check passed, but the PR run reported a missing warp kick. The original code chose the first entity in storage order and the general hold could return the caster to its starting position. Fixed both and ran all 19 GameTests locally with a second off-axis enemy in the regression. Configured checkout-only commit attribution per owner request.
* 17:10 · Both builds passed for f581f74. [#15](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/15) merged as df99ce6. Origin and the local author and committer were verified before commit.
* 17:18 · [ADR 14](docs/adr/0014-domains.md) and [Void smoke run](docs/qa/playtests/domains/). Domain fields, resistance and two CE arts on feat/domain-realms. 57 unit tests and 21 server tests pass. The matrix lists remaining domain gaps. Client reported missing kit garments. Prioritize native item registration and a first-use path for ordinary players. Phase 4 remains open.

## 2026-12-18 UTC

* 01:13 · Resumed after [#16](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/16) merged at cab431d. Local identity and both origin URLs confirmed. Reviewed the completed Jogo run. It exposed missing inventory sprites.
* 01:15 · [ADR 15](docs/adr/0015-start-and-items.md), [survival client](docs/qa/playtests/roster/) and starter tests. 242 inventory IDs, 20 selectable presets across 17 techniques, one-time claims and the /jjk command family. Protocol 3 carries server roster snapshots. Heroic Productions supplied the original designs and assets.
* 01:21 · Verified 57 unit tests and 23 required GameTests after applying kit health before sync. Final client runs loaded the shared atlas cleanly. Generated 0.1.0-preview.1 JAR and mrpack and verified the five download hashes. This is a Phase 4 development build. Continue native technique helpers, summons and character-by-character behavior tests. Neither milestone gate is complete.
* 01:30 · [#17](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/17) exposed intermittent first-strike and Lapse assertions. Extra world trials also reproduced a Warp miss at the edge of the loaded structure. Both cross-chunk fixtures now force the same boundary crossing regardless of seed. Independent test worlds at (13749717, 6468255) and (11991758, 5742920) passed 23/23 each. See [defects](docs/qa/defects.md).
* 01:32 · Both checks passed on 1b1d86a and [#17](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/17) merged as 35b2384. Annotated v0.1.0-preview.1 points to the identical tested tree. Draft created, but the workspace credential was rejected by the release asset host. The manual staging workflow requires a merged preview tag and successful Verify NeoForge push for exactly that tag, then checks the package hashes and attaches the CI binary to a draft.
* 01:36 · [Preview 1](https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/tag/v0.1.0-preview.1) published through the staging workflow. Verified public SHA256SUMS, the six files in the pack and 8,551 JAR entries against the local build. The published JAR with the four server libraries passed 23 required GameTests.
* 12:33 · [Megumi playtest](docs/qa/playtests/shadows/). Registered eleven transient mobs on the server and their GeckoLib renderers on the client. Fixed a converter error that mistook the hand sign animation for a summon. All 26 required GameTests pass, including the new ownership, healing and attack fixtures. Protocol 4 is required for the new registries.
* 12:40 · [PR 19](https://github.com/x-TheFox/Cursed-Reality-Boundless/pull/19) passed both GitHub builds and merged as ea76064. [Todo and Absorption](docs/qa/playtests/techniques/) exercised both swap modes and a Power Punch in Survival on a dedicated server. Added Pain Killer for self and others. Local build passed 57 unit tests and 32 GameTests. Preview 2 retains the open parity gates.
* 12:47 · [Preview 2](https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/tag/v0.1.0-preview.2) at 8915367 (PR 20). [Tag build](https://github.com/x-TheFox/Cursed-Reality-Boundless/actions/runs/50297840674) and [asset staging](https://github.com/x-TheFox/Cursed-Reality-Boundless/actions/runs/50298118519) passed. Both public downloads passed SHA-256. The index resolved all six files by size, SHA-1 and SHA-512. All 8,565 file contents matched the locally tested archive. Loaded the downloaded JAR and four server libraries into a fresh GameTest server. All 32 required tests passed. [Flight and charge captures](docs/qa/playtests/shadows/) now confirm visibility for all 11 familiar types. The release verifier rejects missing clips and models, invalid PNG headers and unreachable spawn counters.
* Next work includes the encounter and subjugation loop, Mahoraga adaptation, damage and grab helpers, costume binding, survival leveling and scripted boss control. Keep the open gates in [the ledger](docs/progress/PARITY.md). The two preview tags are combat test builds.

## Progression on the Preview 3 development line

* Implemented the XP curve, promotions, physical and energy investments, first Black Flash rewards and Stats Manual in [ADR 18](docs/adr/0018-progression.md). Source checks and remaining gaps are in the [parity matrix](docs/qa/parity_matrix.md).
* Local build passed 58 JUnit tests and 36 required GameTests. [Two profiles, promotion and respawn](docs/qa/playtests/progression/) ran on a dedicated server. Preview 2 clients need an upgrade for the new screen packet.
* Next work includes natural curse encounters, mission credit, bosses and the outstanding technique, presentation and multiplayer checks. No parity release yet.

## Ordinary curse encounters

* Registered 25 ordinary curses. 22 have biome rules. [Client run and source table](docs/qa/playtests/encounters/) cover the roster, natural daytime spawns and the 200 XP award. The Java [local density limit](docs/adr/0019-curse-encounters.md) is configurable.
* Local build passed 60 JUnit tests and 41 required GameTests including autonomous pursuit, poison, range and credit exclusion, biome membership, natural density and encounter bypass. Repeating the converter produced identical registry and spawn data.
* Mission assignment and completion, special attacks, flight, bosses, model timing and sound still need work. Model visibility alone does not establish full combat behavior.

## Phone hunts and Preview 3 candidate

* Nine ordinary sorcerer hunts are available. [ADR 20](docs/adr/0020-phone-hunts.md) explains the restricted draw and the separate mission and XP selectors. [The client test](docs/qa/playtests/missions/) spent points using the slider and received exactly 100 XP after a 30-curse mission.
* Local build passed 61 JUnit and 43 server tests. Packaging now verifies phone targets and the 25 ordinary curse bindings in the distributed JAR alongside the 11 shikigami. The candidate requires protocol 5 on clients and servers.
* Preserve the open [parity gates](docs/qa/parity_matrix.md). Other mission types, natural sorcerer NPCs, full fight behavior, story and presentation checks remain open.

## Preview 3 published

* [Public installer and JAR](https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/tag/v0.1.0-preview.3), [checksums, server tests and clean survival login](docs/qa/playtests/preview3/). All 43 required GameTests passed from the public file. The saved player profile preserved the new mission and investments. This tag is a development preview.

## Preview 4 development · ordinary sorcerers

* [Seven sorcerer bindings and a Watcher mission](docs/qa/playtests/sorcerers/), [ADR 21](docs/adr/0021-sorcerers.md). Five natural spawn entries, two summon-only Grade 1 forms and eight additional assignments. Matched a villager objective on Jogo and verified pursuit and melee contact on a dedicated client.
* The first local build passed 61 JUnit and 46 GameTests. Protocol 6 requires matching client and server builds. Preview 3 remains the published build. Special attacks, outfit drops, negative fields, story acquisition and waypoint quests still need work.
