# Port and release tools

A regular Java build uses the converted files in `src/main/resources`. It needs Java 21 and the Gradle wrapper. Run `./gradlew build` from the repository root to build the mod and run unit tests and server GameTests.

## Regenerate from Jujutsu Awakening 1.82 Modulo

Use a clean working branch. The converters write tracked assets and reports. Point `JJA_ROOT` at an extracted, read-only source tree with `Behaviour/JujutsuAwa` and `Resource/JujutsuAwa` under it. Use Python 3.11 or later, Pillow, and a JDK 21 on PATH. Run the steps in order from the repository root.

```sh
export JJA_ROOT="/path/to/extracted/pack"
python3 tools/jja/catalog.py
python3 tools/jja/movesets.py
python3 tools/jja/convert.py
python3 tools/jja/timelines.py
python3 tools/jja/abilities.py
python3 tools/jja/domains.py
python3 tools/jja/items.py
python3 tools/jja/familiars.py
git diff --stat
./gradlew build
```

* `common.py` supplies Bedrock JSON parsing and path resolution. `catalog.py` and `movesets.py` write research inventories. For a separate camera audit, use `python3 tools/jja/camera_audit.py --records`.
* `convert.py` converts resource pack artwork, animations, translations and sounds. It imports `playeranim.py`. Check the [conversion report](../architecture_and_research/catalog/conversion_report.md) for omissions.
* `timelines.py` compiles countdown scripts. `abilities.py` resolves click gates and produces the [input ledger](../docs/progress/abilities.md). `domains.py` connects domain triggers to arena stages.
* `items.py` invokes `AtlasIcons.java` to check sprites. `familiars.py` follows transformation functions and validates geometry, textures, animations and translated names.
* For playback examples see [harness](harness/) and [client observations](../docs/qa/playtests/). These scripts use development-only inputs.

Review the resulting diff. Asset conversion alone cannot show gameplay equivalence. Check a real client and dedicated server after modifying scripts or renderers.

## Verify a release

Run `python3 tools/release/pack.py` after building. It opens the versioned JAR in `build/libs`, checks its ZIP integrity and metadata, resolves the summon templates and emits an importable Modrinth index and `SHA256SUMS`. Run `(cd build/libs && sha256sum --check SHA256SUMS)` to verify the outputs.

The pack references the matching GitHub release JAR and the library versions in [dependencies.json](release/dependencies.json). It requires the JAR to be available at that public URL before launcher import. The [staging workflow](../.github/workflows/preview.yml) uses a successful tagged Verify NeoForge build and a matching draft release. Review the uploaded assets before publication and recheck their checksums from the public download.

### Ordinary curses

After the model, language and animation conversions, run `python3 tools/jja/curses.py` with `JJA_ROOT` pointing to the Modulo extraction. This rebuilds the 25 ordinary curse records and three NeoForge biome modifiers for 22 of those types. Regeneration checks the referenced models, textures, animations and names, and fails if the source counts change. [ADR 19](../docs/adr/0019-curse-encounters.md) explains the limited parse repair for two spawn rules.

### Sorcerer missions

Run `python3 tools/jja/missions.py` with the same source root to rebuild `data/crb/missions.json`. The nine ordinary hunts link the sorcerer rolls to the grade credit functions, participation ranges, counts and XP. Keep repeated rolls in order. [ADR 20](../docs/adr/0020-phone-hunts.md) lists the assignments outside this pool. The dev client harness also accepts `use` for main hand interaction and `click X Y` for a left click relative to the current screen center in scaled GUI units.

### Sorcerer encounters and curse missions

With the same source root, run `python3 tools/jja/sorcerers.py` after entity and language conversion, then `python3 tools/jja/missions.py`. These steps produce the seven sorcerer bindings, five overworld spawn entries and both sides of the phone table. The pack verifier checks all layers and requires a reachable target for each of the 17 assignments. See [ADR 21](../docs/adr/0021-sorcerers.md) for the higher-grade credit repair.
