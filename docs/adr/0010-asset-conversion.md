# 0010 · Convert the Modulo pack offline

**Accepted** for JJKA 1.82. Input packs are mounted read-only. Keep the existing converter and extend it. The intake run reports 1,672 distinct animations, 391 geometries, 4,186 distinct particle ids, 458 OGG files and 242 item models. A file count includes duplicates and unresolved aliases.

| Approach | 1.21.1 fit | Startup | Multiplayer | Maintenance | Fidelity |
|---|---:|---:|---:|---:|---:|
| Compile static pack data, resolve bindings by owner, attach Java behavior | 5 | 4 | 5 | 4 | 4 |
| Parse the whole Bedrock tree in each client | 2 | 1 | 2 | 2 | 5 |
| Hand-author Java replacements | 5 | 5 | 4 | 1 | 2 |

Scores are engineering estimates from 1 to 5. Compiled resources let a dedicated server run simulation without client graphics. The [animation loader tests](../../src/test/java/io/github/xthefox/crb/assets/LibraryLoadingTest.java) exercise GeckoLib and PAL. The runtime retains per-effect UV stepping, avoids stitching wide sheets, and imports occupied glyph cells losslessly. Keep multiple source basenames distinct, use the first definition of an id consistently and document duplicates. Resolve sound paths against the Java 1.21.1 asset index. Unresolved source references are reviewed separately. Animations preserve source events alongside baked tracks. Avoid arbitrary expression evaluation in offline baking.

A new pack needs another conversion and review of its report. Revert a converter change together with all its generated resources. Revisit if a new source uses another animation hierarchy, engine material or compressed audio family. Source evidence comes from the RP animations, sounds/sound_definitions.json, entity, particles, font and textures trees, BP items and functions, and the [conversion report](../../architecture_and_research/catalog/conversion_report.md).
