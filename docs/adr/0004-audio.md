# 0004 · Keep OGG playback inside Minecraft

**Accepted.** Native sounds.json plus the sound manager scores 5/5 for engine compatibility and user volume control, 4/5 for positional fidelity. A separate OpenAL mixer scores 2/5 for engine compatibility, 2/5 for volume control and 5/5 for routing. The second option would duplicate the output device lifecycle. Both can run locally from accepted moves. The native option avoids that maintenance burden.

Index all 458 supplied OGG files by normalized path, preserve stream flags, verify references, report ambiguous / missing files and use the verified vanilla thunder paths. The 19 .fsb files are Bedrock vanilla replacements. Keep Java vanilla movement and environmental sounds in their place. Re-evaluate if a gameplay cue depends on an FSB-only recording. Evidence comes from RP/sounds/sound_definitions.json, asset index 17 and [sound checks](../../src/test/java/io/github/xthefox/crb/assets/ConvertedAssetsTest.java).
