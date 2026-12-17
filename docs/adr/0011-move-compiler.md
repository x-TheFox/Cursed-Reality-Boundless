# 0011 · Compile input gates and countdown programs separately

**Accepted.** The 1.82 BP now has 2,131 function files and 14 script modules. The old click parser misses the Shrine dispatcher, alternate cooldown names, localized messages and third Void variant. Repeating these mistakes by manually entering every value would make later audits difficult.

| Approach | 1.21.1 fit | Per tick cost | Multiplayer | Maintenance | Fidelity |
|---|---:|---:|---:|---:|---:|
| Translate the Bedrock commands at runtime | 1 | 1 | 2 | 2 | 3 |
| Compile gate tables and indexed timelines, native handlers for stateful mechanics | 5 | 4 | 5 | 4 | 4 |
| Write a Java method for every line | 5 | 4 | 5 | 1 | 3 |

Higher estimates are better. Use the middle option. A build-time step reads the source selectors, ordered score mutations, language aliases and function dispatch. Native handlers implement actor ownership, summons, domains and script events. The server resolves the input, debits the profile and runs the countdown. Both sides can derive timings from local data. Clients only perform presentation. A start event gives time, seed and actor. Corrections report divergent branches. A live move must time out and clean up even after interruption.

Trace generated rows to BP/functions/{technique}/*_click.mcfunction, *_moves.mcfunction or base_cmds.mcfunction and the indexed target timeline. BP/scripts/traits.js lines 4–42 and index.js lines 2248–2297 replace the old Six Eyes bonus and passive refill assumptions. Preserve the previous Java-only extensions behind configuration. Future grammar changes must fail an explicit check or show up in the coverage report. Revert the data and its reader in the same change if a schema migration fails.
