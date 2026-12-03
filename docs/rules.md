# Rules

The reviewer is line based and heuristic: it matches headings by keywords (synonyms such as Motivation, Options considered,
Rollout, Metrics or Unresolved questions are accepted) and does not judge technical correctness.

## SK062-R01

**What:** no problem section (Problem, Motivation, Background, Context, Goals, Objective, Overview, Summary), or it is empty.
**Why:** reviewers cannot judge a solution without the problem. **Fix:** add a section stating the problem and who is affected.
**Caveat:** any heading with one of those words counts, even if its content is thin.

## SK062-R02

**What:** fewer than two alternatives under an Alternatives or Options heading (sub-headings, or top-level list items).
**Why:** one option is a decision without a comparison. **Fix:** add at least one real alternative, including doing nothing.
**Caveat:** alternatives written as plain prose are not counted.

## SK062-R03

**What:** an alternative with no reason for rejection (words such as rejected, because, since, downside, drawback, ruled out).
Alternatives marked proposed, chosen, selected, recommended or preferred are skipped.
**Why:** an unargued rejection cannot be challenged. **Fix:** state why it was not chosen.
**Caveat:** the check is keyword based.

## SK062-R04

**What:** no risks section (Risks, Drawbacks, Concerns, Threats), or it is empty. **Why:** unnamed risks are not mitigated.
**Fix:** list risks with mitigations. **Caveat:** a heading with these words satisfies the rule.

## SK062-R05

**What:** no migration section (Migration, Rollout, Transition, Upgrade, Cutover) and/or no rollback mention anywhere
(rollback, roll back, revert, back out). **Why:** changes need a way in and a way out. **Fix:** add both steps.
**Caveat:** a rollback is accepted if mentioned in any non-code line.

## SK062-R06

**What:** a success criterion with no number, or no success section (Success, Metrics, Acceptance, Criteria). Only list items
are checked (or each line when there are no list items). **Why:** a target without a figure cannot be verified.
**Fix:** write a measurable target, for example "p95 under 120 s". **Caveat:** written-out numbers are not recognised.

## SK062-R07

**What:** an open question without an owner (`@name`, owner, assignee, DRI, responsible, assigned to) in an Open questions or
Unresolved section. Items such as None or N/A are accepted. **Why:** unowned questions stay open. **Fix:** name who answers it.
**Caveat:** an owner anywhere in the item text counts.
