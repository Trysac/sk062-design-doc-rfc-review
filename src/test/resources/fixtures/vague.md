# RFC 15: Queue
## Problem
Exports time out.
## Alternatives
### Option A (proposed)
Worker pool.
### Option B
Rejected because it is slow.
## Risks
- Backlog.
## Migration and rollback plan
Flag it. Rollback: disable the flag.
## Success criteria
- Better performance
## Open questions
- Retention? Owner: @alice
