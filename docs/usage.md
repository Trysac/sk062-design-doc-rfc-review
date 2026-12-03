# Usage

## Commands

- `rfcreview check <file.md> [--format json|md]` reviews a document. The default format is `json`.
- `rfcreview template` prints an RFC skeleton that passes every rule once filled in.
- `rfcreview rules` lists the rule ids and titles.
- `rfcreview --help` prints the usage line.

## JSON output

One line: `{"file", "verdict", "sections": [{heading, level, line, end_line, kind}], "findings": [{rule, line, section, message}]}`.
Findings are ordered by line, rule id and message, so output is byte-identical across runs.

The verdict is `ready` (no findings), `ready-with-changes` (only R03, R06 or R07 findings) or `not-ready` (any of R01, R02, R04, R05).

## Limits

Documents above 1,048,576 characters are refused with the error code `input_too_large`; a blank document gives `empty_input`.

## Exit codes

0 no findings, 1 findings, 2 usage error (errors print `error [code]: message` on stderr).
