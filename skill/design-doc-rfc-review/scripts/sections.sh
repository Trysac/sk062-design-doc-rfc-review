#!/bin/sh
# Review a design doc: prints file:line: RULE message. Exit 0 none, 1 findings, 2 usage.
if [ "$#" -ne 1 ] || [ ! -s "$1" ]; then
  echo "usage: sections.sh <file.md> (the file must exist and not be empty)" >&2
  exit 2
fi
file="$1"
out=$(awk -v name="$file" '
function report(at, rule, msg) { printf "%s:%d: %s %s\n", name, at, rule, msg; found = 1 }
{ line++ }
/^(```|~~~)/ { infence = !infence; next }
infence { next }
tolower($0) ~ /roll-?back|roll back|revert|back out/ { hasrollback = 1 }
/^#+[ \t]+/ {
  match($0, /^#+/)
  lvl = RLENGTH
  low = tolower($0)
  if (cat == "alternatives" && lvl > altlevel) { altchild++; next }
  cat = ""
  if (low ~ /open question|unresolved|questions/) cat = "openq"
  else if (low ~ /success|metric|acceptance|criteria|measur/) cat = "success"
  else if (low ~ /risk|drawback|concern|threat/) cat = "risks"
  else if (low ~ /alternative|options? |option$|considered/) cat = "alternatives"
  else if (low ~ /migrat|rollout|roll-out|transition|upgrade|cutover|roll-?back|roll back|revert|back out/) cat = "migration"
  else if (low ~ /problem|motivation|background|context|goal|objective|overview|summary/) cat = "problem"
  if (cat == "problem") hasproblem = 1
  if (cat == "risks") hasrisks = 1
  if (cat == "success") hassuccess = 1
  if (cat == "alternatives" && !hasalt) { hasalt = 1; altline = line; altlevel = lvl }
  if (cat == "migration" && low ~ /migrat|rollout|roll-out|transition|upgrade|cutover/) hasmigration = 1
  next
}
cat == "alternatives" && /^[-*+][ \t]/ { altitem++ }
cat == "success" && /^([-*+]|[0-9]+[.)])[ \t]/ {
  t = $0
  sub(/^([-*+]|[0-9]+[.)])[ \t]+/, "", t)
  if (t !~ /[0-9]/) report(line, "SK062-R06", "success criterion is not measurable")
}
cat == "openq" && /^[-*+][ \t]/ {
  t = tolower($0)
  item = t
  sub(/^[-*+][ \t]+/, "", item)
  sub(/[ \t]+$/, "", item)
  if (item ~ /^(none|n\/a|no open questions)\.?$/) next
  if (t !~ /@[a-z0-9]|(owner|dri|assignee)[ \t]*[:=-][ \t]*[^ \t]/) report(line, "SK062-R07", "open question has no owner")
}
END {
  if (!hasproblem) report(1, "SK062-R01", "no problem section")
  alts = (altchild > 0) ? altchild : altitem
  if (alts < 2) report(hasalt ? altline : 1, "SK062-R02", "fewer than two alternatives")
  if (!hasrisks) report(1, "SK062-R04", "no risks section")
  if (!hasmigration) report(1, "SK062-R05", "no migration plan section")
  if (!hasrollback) report(1, "SK062-R05", "no rollback plan")
  if (!hassuccess) report(1, "SK062-R06", "no success criteria section")
  exit (found ? 1 : 0)
}
' "$file")
status=$?
if [ -n "$out" ]; then
  printf '%s\n' "$out" | sort -t: -k2,2n
fi
exit "$status"
