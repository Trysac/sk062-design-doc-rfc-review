package io.github.trysac.design_doc_rfc_review

/** A Markdown heading and the lines it spans. */
public data class Section(
    /** Heading text without the leading hashes. */
    val heading: String,
    /** Heading level, 1 to 6. */
    val level: Int,
    /** One-based line of the heading. */
    val line: Int,
    /** One-based last line of the section, including nested sections. */
    val endLine: Int,
    /** Detected kind: problem, alternatives, risks, migration, success, open_questions or other. */
    val kind: String,
)

/** One finding of a rule. */
public data class Finding(
    /** Rule id, for example SK062-R01. */
    val rule: String,
    /** One-based line the finding refers to. */
    val line: Int,
    /** Heading of the section the finding refers to, or null for the whole document. */
    val section: String?,
    /** Human readable message. */
    val message: String,
)

/** The result of reviewing a document. */
public data class Review(
    /** Sections in document order. */
    val sections: List<Section>,
    /** Findings ordered by line, rule and message. */
    val findings: List<Finding>,
    /** One of ready, ready-with-changes or not-ready. */
    val verdict: String,
)

/** Reviews design docs and RFCs written in Markdown. Pure and deterministic; reads nothing but its argument. */
public object Analyzer {
    /** Maximum accepted document size in characters. */
    public const val MAX_CHARS: Int = 1_048_576

    private val BLOCKING = setOf(Rules.R01, Rules.R02, Rules.R04, Rules.R05)

    /**
     * Reviews [text] and returns sections, findings and a verdict.
     *
     * @throws RfcReviewException with code `empty_input` for a blank document or `input_too_large` above [MAX_CHARS]
     */
    public fun review(text: String): Review {
        if (text.isBlank()) {
            throw RfcReviewException("empty_input", "The document is empty")
        }
        if (text.length > MAX_CHARS) {
            throw RfcReviewException("input_too_large", "The document exceeds $MAX_CHARS characters")
        }
        val lines = text.split("\n").map { it.trimEnd('\r') }
        val fenced = Markdown.fencedMask(lines)
        val doc = Doc(lines, fenced, Markdown.parseSections(lines, fenced))
        val findings =
            listOf(
                Checks.problem(doc),
                Checks.alternatives(doc),
                Checks.risks(doc),
                Checks.migration(doc),
                Checks.success(doc),
                Checks.openQuestions(doc),
            ).flatten()
                .sortedWith(compareBy<Finding>({ it.line }, { it.rule }, { it.message }))
        return Review(doc.sections, findings, verdictOf(findings))
    }

    private fun verdictOf(findings: List<Finding>): String =
        when {
            findings.isEmpty() -> "ready"
            findings.any { it.rule in BLOCKING } -> "not-ready"
            else -> "ready-with-changes"
        }
}
