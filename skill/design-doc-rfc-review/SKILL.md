---
name: design-doc-rfc-review
description: "Review a design doc or RFC in Markdown: alternatives, risks, migration and rollback plan, success criteria, open questions and ownership. Reports gaps with section references. File-only. Use when reviewing a design doc or RFC before it is approved."
metadata:
  version: "1.0.0"
---

# design-doc-rfc-review (Lite)

## When to use

Use when asked to review a design doc or RFC (`design.md`, `rfc-*.md`, `docs/rfcs/`), to say what is missing, or whether
alternatives, migration and rollback are covered. Use it only on the user's own documents.

## When NOT to use

- Reviewing code that implements the design: use the stack review skill, such as spring-boot3-review or go-service-patterns.
- Turning product requirements into testable stories: use prd-acceptance-criteria-verifiable.
- Infrastructure architecture against cloud pillars: use well-architected-iac-review.
- Docs not in Markdown: the section check reads Markdown headings.
- Making the decision: the review lists gaps; approval stays with the owners.

## Agent flow

1. Read the document and its context.
2. Run `sh scripts/sections.sh <file.md>`; it prints `file:line: RULE message` and exits 0 (none), 1 (findings) or 2 (usage).
3. Go through the findings and the checklist in `references/checklist.md`.
4. Question each rejected alternative and its reason.
5. Check that every success criterion has a number.
6. Propose wording for each gap.
7. Give a verdict: ready, ready with changes, or not ready.

The script covers R01, R02, R04, R05, R06 and R07. It works without building anything.
Technical correctness of the design is out of scope.
