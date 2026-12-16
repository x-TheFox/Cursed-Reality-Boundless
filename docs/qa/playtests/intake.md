# Initial Java build · 16 December 2026

Revision `b7b4231`, Linux amd64, Temurin 21.0.13.1, 2 virtual CPUs, 8 GiB memory limit. Rebuilt with the project wrapper, cached dependencies and `--offline build --rerun-tasks`. Gradle executed 13 tasks in 126 seconds.

| Check | Observed |
|---|---|
| Dedicated GameTest server | All 15 required tests passed in 8.675 s |
| JUnit | 51 tests across 11 suites, zero failures, errors or skips |
| Previous mod archive | 84 MiB, loader metadata present |
| Supplied packs | All three containers passed ZIP CRC verification. Behavior-variant diff confined to the impact-frame default |

The tests establish existing functionality for ownership, the basic combat system, portions of Limitless and conversion of the previous pack. The original `Techniques.init` calls only `Limitless.init`, with no domain. Neither a kit file nor a registered technique ID proves that a corresponding action is playable.
