# RFC 16: Queue
## Unresolved questions
- Retention? Owner: @alice
## Metrics
- p95 under 120 s
## Rollout and revert plan
Flag it.
## Concerns
- Backlog.
## Options considered
### Option A (recommended)
Worker pool.
### Option B
Discarded because it is slow.
## Motivation
Exports time out.
