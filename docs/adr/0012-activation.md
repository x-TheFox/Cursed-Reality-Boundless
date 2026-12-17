# ADR 0012 · Source-driven activation

## Status

Accepted for Modulo 1.82.

## Context

A click function tests a held Bedrock item, tags, inputs and score ranges, then sets a countdown. Separate functions dispatch a positive countdown to a named program. Their file names and form tags are not unique. An example is `sukuna/sukuna_click:113` paired with `sukuna/attacks/sukuna_moves`. The same tag starts an opening and later runs an active shrine. The earlier catalog missed actions nested under execute and some branches with an explicit target after the selector.

## Options considered

| Choice | Advantage | Tradeoff |
|---|---|---|
| Code every key manually | Easy to hand-tune individual spells | Repeated costs, selectors and stale metadata |
| Run Bedrock commands on Java | Keeps the original text | Incompatible command sets, entity and permission semantics |
| Compile resolved branches with source coordinates | Share one immutable client and server table, validate every entry | New script idioms require explicit parser changes |

## Decision

Compile [ability_book.json](../../src/main/resources/data/crb/ability_book.json) under [ADR 0011](0011-move-compiler.md) with [abilities.py](../../tools/jja/abilities.py). Require a dispatcher for each action. Resolve multiple summon paths by their taming tags, combat paths by item and domains by counter. Use the replacement soul route for Mahito when the source retains two first forms. Group variants by item, pin domain casts to slot six and keep inherited Java extensions separate. A released jump in air selects a falling branch when the source tests the block below separately. Each gesture still needs the server's own profile, timers, valid cost and move state.

## Consequences

The artifact is self-contained. Updating 1.82 requires rebuilding the book and retesting the gesture space. A datapack alone cannot change the control layout. Reachability covers the selectors and timeline existence. Gameplay requires independent checks for targets, hits, conditions, timing, choreography and termination. Keep the two inherited joke-item exclusions. Revisit if controls become dynamically server-defined, clients need version negotiation or new fields cannot fit the gesture encoding.

## Evidence

[Compiled branches with citations](../progress/abilities.md) · [Resolver coverage](../../src/test/java/io/github/xthefox/crb/technique/AbilityBookTest.java) · [Dedicated server tests](../../src/main/java/io/github/xthefox/crb/gametest/AbilityGameTests.java).
