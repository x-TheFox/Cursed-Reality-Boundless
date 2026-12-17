# Play connections

All handlers register in CRBNetwork on NeoForge's play registrar. Server handlers use the sender from the connection. A request describes a control gesture. Damage, move eligibility and effect recipients are server decisions.

| Information | Sender | Audience | Validation |
|---|---|---|---|
| Page, slot, modifier bits | Local controls | Server | Resolve learned ability, state, charge and cooldown |
| Attack, movement direction | Local controls | Server | Combat, collision and timer checks |
| Profile | Server | Owner | Attachment snapshot |
| Combat timers | Server | Trackers and owner | Entity ID |
| Start | Server | Trackers and owner | Entity ID, script, seed and counter |
| Conditional state and end | Server | Trackers and owner | Match active seed |
| Scene membership | Server | Single chosen viewer | Entity ID, caster UUID and seed |
| One-shot cue | Server | World audience | Public FX only |

The seed identifies a run even if the same move immediately restarts. Tracking starts provide the current counter instead of replaying the opening. Scripted visual effects run locally. Cleanup must tolerate an end packet arriving after a new start or a missing entity on world unload. The [timing and prediction notes](prediction.md) describe movement.

See [ADR 0009](../adr/0009-network.md) for the instrumentation target. A two-player LAN run tests isolation and rendering. It does not establish peak bandwidth.
