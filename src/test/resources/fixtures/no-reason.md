# RFC 15: Queue
## Problem
Exports time out.
## Alternatives
### Option A (proposed)
Worker pool.
### Option B
Another design.
## Risks
- Backlog.
## Migration and rollback plan
Flag it. Rollback: disable the flag.
## Success criteria
- p95 under 120 s
## Open questions
- Retention? Owner: @alice
