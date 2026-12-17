# ADR 0013 · Account for net cursed energy changes

## Status

Accepted for Modulo 1.82.

## Context

The supplied `scripts/traits.js:3–44` computes a global Six Eyes reduction on net loss. `scripts/index.js:2248–2296` sets the separate passive clock. `functions/energyrefill.mcfunction:23–30` adds all qualifying bonuses. The source separates the activation threshold and amount removed. Two examples are Switch Kick and Lightspeed Dance. This differs from the earlier hand-written assumptions.

## Options considered

| Choice | Advantage | Tradeoff |
|---|---|---|
| Discount at selection | Straightforward display | Lets users start a move they cannot afford and rounds each spend separately |
| Keep a global map of previous scores | Similar to the JS | Requires lifecycle handling around logout, reset and admin edits |
| Track the starting value for the current accounting tick on the profile | One settlement per tick across all spends, explicit resets | Must distinguish an admin assignment from a cost |

## Decision

Check the original CE minimum. Debit the original amount and clamp the balance to the Java range from zero to cap. At player tick settlement, refund Six Eyes loss beyond floor(net loss / 20). Batch recovery updates for up to ten player ticks. Preserve the pending update across idle ticks. A kit swap or admin set resets the baseline. Use 60 ticks between passive gains of ceil(cap / 240) up to 10,000 capacity and 100 thereafter.

## Consequences

A player cannot bypass a 7,500 threshold with 375 CE. Switching kits cannot refund the prior balance. A client may briefly show an older recovering value. The two source cases permitting overdraw stop at zero. Revisit if source debt becomes a separately playable mechanic.

## Evidence

[Energy math](../../src/main/java/io/github/xthefox/crb/combat/EnergyRules.java) · [Clock and rounding tests](../../src/test/java/io/github/xthefox/crb/combat/EnergyRulesTest.java) · [Profile settlement tests](../../src/main/java/io/github/xthefox/crb/gametest/AbilityGameTests.java).
