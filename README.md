# design-doc-rfc-review

Deterministic CLI and agent skill that reviews a design doc or RFC written in Markdown: alternatives,
risks, migration and rollback plan, success criteria, open questions and ownership. It reports gaps with
line references. File-only: no network, no environment reads, the analysed text is never executed.

## Install

Requires JDK 21.

```sh
java scripts/Gradle.java build
```

The CLI entry point is the class `io.github.trysac.design_doc_rfc_review.MainKt` (put the build output and
the Kotlin standard library on the classpath). Below, `rfcreview` stands for that command.

The free Lite skill needs no build: `skill/design-doc-rfc-review/scripts/sections.sh design.md`.

## Use it in an agent

To use it in an agent, copy the folder `skill/design-doc-rfc-review/` to where it looks for skills (Claude Code: `~/.claude/skills/`), start a new session and ask for the task ("Review this design doc.") or call `/design-doc-rfc-review`.

## Usage

```sh
rfcreview check <file.md> [--format json|md]
rfcreview template
rfcreview rules
```

Example:

```sh
printf '# Cache\n\n## Problem\nReads are slow.\n' > design.md
rfcreview check design.md --format md
```

```
# Design doc review: design.md

Verdict: not-ready

## Sections

- line 1: Cache (other)
- line 3: Problem (problem)

## Findings

- SK062-R02 line 1: No alternatives section; at least 2 alternatives are required
- SK062-R04 line 1: No risks section
- SK062-R05 line 1: No migration plan section
- SK062-R05 line 1: No rollback plan
- SK062-R06 line 1: No success criteria section
```

See `docs/usage.md` for the flags and `docs/rules.md` for every rule.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | No findings |
| 1 | One or more findings |
| 2 | Usage error, unreadable file or empty document |

## License

MIT.
