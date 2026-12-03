# Project record

## Objective

Review a design doc or RFC in Markdown: alternatives, risks, migration and rollback plan, success criteria, open questions and ownership. Reports gaps with section references. File-only

## Scope

- In scope: the public API documented in [README.md](../README.md), documented and tested.
- Out of scope: anything that needs dependencies or I/O without an accepted ADR.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 963208 / 97531 |
| Hours (human) | pending measurement |
| Cost (USD) | 1.1261 |

## Factory run sk062 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-03 | generation | claude-sonnet-5-5 | yes | 4738 | 68002 | 7259 | 0 | 0.3593 |
| 2026-12-03 | fix-1 | claude-sonnet-5-5 | no | 20 | 5049 | 23476 | 250078 | 0.2260 |
| 2026-12-03 | fix-2 | claude-sonnet-5-5 | no | 14 | 1845 | 12011 | 130179 | 0.1126 |
| 2026-12-03 | audit | claude-sonnet-5-5 | no | 12 | 4375 | 36370 | 120254 | 0.1467 |
| 2026-12-03 | fix-3 | claude-sonnet-5-5 | no | 22 | 7650 | 29643 | 323744 | 0.1830 |
| 2026-12-03 | fix-4 | claude-sonnet-5-5 | no | 12 | 1268 | 10445 | 102625 | 0.0906 |
| 2026-12-03 | docs | claude-haiku-5-5 | no | 31510 | 9342 | 0 | 0 | 0.0078 |

Total: $1.1261. Prices: Anthropic list prices. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).
