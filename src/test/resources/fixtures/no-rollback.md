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
## Migration plan
Flag it for 2 weeks.
## Success criteria
- p95 under 120 s
## Open questions
- Retention? Owner: @alice
