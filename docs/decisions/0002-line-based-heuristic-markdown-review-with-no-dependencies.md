# Line-based heuristic Markdown review with no dependencies

Status: accepted (generated, pending human review)

## Context

The tool must review design docs deterministically, without network, environment reads or a full Markdown parser, and accept synonym headings in any order.

## Decision

Parse headings and list items line by line (ignoring fenced code), classify sections by keyword regexes, and run seven small rule checks over a Doc model. Findings are sorted by line, rule and message. The Lite skill mirrors the rules in POSIX sh/awk.

## Consequences

The implementation is small, dependency-free and byte-stable across runs. The checks are heuristic: keyword synonyms outside the lists are missed, and a heading that matches a keyword can satisfy a rule with thin content. The documentation states these caveats per rule.
