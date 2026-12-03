package io.github.trysac.design_doc_rfc_review

/** Built-in document templates. */
public object Templates {
    /** An RFC skeleton that passes every rule once the placeholders are filled in. */
    public const val RFC: String = """# RFC: <title>

## Problem
Describe the problem and who is affected.

## Alternatives
### Option A (proposed)
Describe the option.

### Option B
Describe the option. Rejected because <reason>.

## Risks
- <risk> and its mitigation.

## Migration and rollback plan
Describe the steps. Rollback: <how to revert>.

## Success criteria
- p95 latency below 200 ms within 30 days.

## Open questions
- <question> (owner: @name)
"""
}
