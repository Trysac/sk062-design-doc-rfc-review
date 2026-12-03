package io.github.trysac.design_doc_rfc_review

/** Description of one review rule. */
public data class RuleInfo(
    /** Rule id, for example SK062-R01. */
    val id: String,
    /** Short title of the rule. */
    val title: String,
)

/** The rules applied by the reviewer. */
public object Rules {
    /** No problem section. */
    public const val R01: String = "SK062-R01"

    /** Fewer than two alternatives. */
    public const val R02: String = "SK062-R02"

    /** Alternative without a reason for rejection. */
    public const val R03: String = "SK062-R03"

    /** No risks. */
    public const val R04: String = "SK062-R04"

    /** No migration or rollback plan. */
    public const val R05: String = "SK062-R05"

    /** Success criteria that are not measurable. */
    public const val R06: String = "SK062-R06"

    /** Open question without an owner. */
    public const val R07: String = "SK062-R07"

    /** Every rule in id order. */
    public val all: List<RuleInfo> =
        listOf(
            RuleInfo(R01, "No problem section"),
            RuleInfo(R02, "Fewer than two alternatives"),
            RuleInfo(R03, "Alternative without a reason for rejection"),
            RuleInfo(R04, "No risks"),
            RuleInfo(R05, "No migration or rollback plan"),
            RuleInfo(R06, "Success criteria not measurable"),
            RuleInfo(R07, "Open question without an owner"),
        )
}
