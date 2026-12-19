# Preview 3 public package verification

The [public prerelease](https://github.com/x-TheFox/Cursed-Reality-Boundless/releases/tag/v0.1.0-preview.3) points at `ffd3873dcd40f969fb7775203517e4ecaf581610`. The [tag build](https://github.com/x-TheFox/Cursed-Reality-Boundless/actions/runs/50515228806) and [asset upload](https://github.com/x-TheFox/Cursed-Reality-Boundless/actions/runs/50515450936) passed.

| Download | Verified SHA-256 |
|---|---|
| crb-0.1.0-preview.3.jar | `cfd9d5a1c2f45ff13e2a015c1fb044a1ba34bfd6c4fa0e92f4cfd96578793b83` |
| crb-0.1.0-preview.3.mrpack | `53a847eef687ddcc5d9b2689469722799d923d830de012ecd447eb1a13419a27` |

Downloaded both files and SHA256SUMS from the public GitHub release. All 8,592 uncompressed JAR entries matched the locally tested candidate. The installer declared Minecraft 1.21.1 and NeoForge 21.1.219. Resolved all six files, checked lengths and hashes and applied each side's dependency flags. The client used the released mod and five libraries, the dedicated server used the mod and four libraries. Removed project classes, development resources and library paths from the launch classpath.

* All 43 required server GameTests passed from the downloaded JAR. The build also passed 61 JUnit tests.
* Connected an unprivileged fresh survival client to a loopback server. Hostile spawning was off to isolate startup and controls. Used `/jjk start absorption`, opened [the manual](installed_stats.png), clicked the slider and Invest, then requested [a mission](installed_state.png). Received a five-curse assignment worth 20 XP. `/jjk state` returned Level 1, 0/30 XP and zero available points.
* After logout the saved player data contained Endurance 2, investment balance 0, the active `killquest_5curses_lowgrade` flag, the phone and the manual. This validates a fresh install and persisted progression. The test launched the resolved files directly. It did not exercise a particular launcher's import UI, public authentication, audio playback or all gameplay.
