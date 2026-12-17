# Port verification ledger

A compiled timeline is evidence of extraction. A verified behavior requires a named test with an observed result. Citations below refer to Jujutsu Awakening 1.82 Modulo, both impact preferences.

| Behavior | Bedrock evidence | Java evidence | Remaining checks and differences |
|---|---|---|---|
| Static visuals and audio | Resource pack geometry, animations, sounds and particles | [Conversion report](../../architecture_and_research/catalog/conversion_report.md) | FSB fallbacks, particle materials, runtime model binding |
| Countdown scripts | Behavior functions and client animation events | 728 indexed by timelines.py | Native scripted mechanics require per-ability checks |
| Limitless charge and impact | limitless/limitless_click, limitless/limitless_moves | [Two-client capture](../qa/playtests/modulo/README.md) | Grounded Purple with one golem only. Missing costume items |
| Personal camera | Camera and screen selectors | [Viewer isolation](../qa/playtests/modulo/README.md) | Explicit grants, scene switches, teardown and load tests |
