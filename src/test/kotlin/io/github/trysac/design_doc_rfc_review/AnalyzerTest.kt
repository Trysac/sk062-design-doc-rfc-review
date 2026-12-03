package io.github.trysac.design_doc_rfc_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

/** Loads test fixtures from the classpath. */
internal object Fixtures {
    fun load(name: String): String =
        Fixtures::class.java.getResource("/fixtures/$name")?.readText() ?: error("missing fixture $name")
}

/** Rule tests of the analyzer. */
class AnalyzerTest {
    private fun doc(vararg lines: String): String = lines.joinToString("\n") + "\n"

    private fun rules(text: String): List<String> = Analyzer.review(text).findings.map { it.rule }

    @Test
    fun completeDocumentHasNoFindings() {
        val review = Analyzer.review(Fixtures.load("complete.md"))
        assertEquals(emptyList<Finding>(), review.findings)
        assertEquals("ready", review.verdict)
    }

    @ParameterizedTest
    @CsvSource(
        "no-problem.md,SK062-R01",
        "one-alt.md,SK062-R02",
        "no-reason.md,SK062-R03",
        "no-risks.md,SK062-R04",
        "no-rollback.md,SK062-R05",
        "vague.md,SK062-R06",
        "no-owner.md,SK062-R07",
    )
    fun plantedGapIsReported(
        file: String,
        rule: String,
    ) {
        assertEquals(listOf(rule), rules(Fixtures.load(file)))
    }

    @Test
    fun everyRuleIsAbsentFromTheCompleteDocument() {
        val found = rules(Fixtures.load("complete.md"))
        Rules.all.forEach { assertFalse(it.id in found) }
    }

    @Test
    fun findingsCiteTheRightLines() {
        assertEquals(
            4,
            Analyzer
                .review(Fixtures.load("one-alt.md"))
                .findings
                .single()
                .line,
        )
        assertEquals(
            7,
            Analyzer
                .review(Fixtures.load("no-reason.md"))
                .findings
                .single()
                .line,
        )
        assertEquals(
            14,
            Analyzer
                .review(Fixtures.load("vague.md"))
                .findings
                .single()
                .line,
        )
        assertEquals(
            16,
            Analyzer
                .review(Fixtures.load("no-owner.md"))
                .findings
                .single()
                .line,
        )
    }

    @Test
    fun verdictsFollowTheSeverity() {
        assertEquals("not-ready", Analyzer.review(Fixtures.load("one-alt.md")).verdict)
        assertEquals("ready-with-changes", Analyzer.review(Fixtures.load("no-reason.md")).verdict)
    }

    @Test
    fun synonymHeadingsInAnotherOrderAreAccepted() {
        val review = Analyzer.review(Fixtures.load("reordered.md"))
        assertEquals(emptyList<Finding>(), review.findings)
        assertEquals(
            listOf(
                "other",
                "open_questions",
                "success",
                "migration",
                "risks",
                "alternatives",
                "alternatives",
                "alternatives",
                "problem",
            ),
            review.sections.map { it.kind },
        )
    }

    @Test
    fun missingRollbackMessageIsSpecific() {
        val finding = Analyzer.review(Fixtures.load("no-rollback.md")).findings.single()
        assertEquals("No rollback plan", finding.message)
    }

    @Test
    fun blankDocumentIsRejected() {
        assertEquals("empty_input", assertThrows<RfcReviewException> { Analyzer.review("  \n ") }.code)
    }

    @Test
    fun oversizedDocumentIsRejected() {
        val error = assertThrows<RfcReviewException> { Analyzer.review("a".repeat(Analyzer.MAX_CHARS + 1)) }
        assertEquals("input_too_large", error.code)
    }

    @Test
    fun headingsInsideFencesAreIgnored() {
        val review = Analyzer.review(doc("# T", "```", "## Risks", "```"))
        assertEquals(1, review.sections.size)
        assertTrue(Rules.R04 in review.findings.map { it.rule })
    }

    @Test
    fun listAlternativesAreChecked() {
        val review = Analyzer.review(doc("## Alternatives", "- A: x, rejected because y", "- B: z"))
        assertEquals(listOf(3), review.findings.filter { it.rule == Rules.R03 }.map { it.line })
        assertFalse(Rules.R02 in review.findings.map { it.rule })
    }

    @Test
    fun continuationLinesCountAsReason() {
        val text = doc("## Alternatives", "- A: x", "  ruled out by cost", "- B: y", "  rejected for latency")
        assertFalse(Rules.R03 in rules(text))
    }

    @Test
    fun alternativesSectionWithoutItemsIsR02() {
        val finding = Analyzer.review(doc("## Alternatives", "Only text")).findings.first { it.rule == Rules.R02 }
        assertTrue(finding.message.startsWith("Found 0"))
    }

    @Test
    fun missingAlternativesSectionIsR02() {
        assertTrue(Rules.R02 in rules(doc("## Problem", "x")))
    }

    @Test
    fun paragraphCriteriaAreCheckedLineByLine() {
        val review = Analyzer.review(doc("## Success criteria", "Faster is better", "under 5 ms"))
        assertEquals(listOf(2), review.findings.filter { it.rule == Rules.R06 }.map { it.line })
    }

    @Test
    fun introLineBeforeItemsIsIgnored() {
        assertFalse(Rules.R06 in rules(doc("## Success criteria", "We will measure:", "- latency under 5 ms")))
    }

    @Test
    fun emptySectionsAreReportedAtTheirHeading() {
        val review = Analyzer.review(doc("## Problem", "", "## Risks", "", "## Success criteria", ""))
        val wanted = setOf(Rules.R01, Rules.R04, Rules.R06)
        assertEquals(
            listOf(Rules.R01 to 1, Rules.R04 to 3, Rules.R06 to 5),
            review.findings.filter { it.rule in wanted }.map { it.rule to it.line },
        )
    }

    @Test
    fun noneIsAnAcceptableOpenQuestion() {
        assertFalse(Rules.R07 in rules(doc("## Open questions", "- None")))
    }

    @Test
    fun ownerOnAContinuationLineCounts() {
        assertFalse(Rules.R07 in rules(doc("## Open questions", "- Which store?", "  Owner: @bob")))
    }

    @Test
    fun documentWithoutOpenQuestionsHasNoR07() {
        assertFalse(Rules.R07 in rules(doc("## Problem", "x")))
    }

    @Test
    fun rollbackMentionedInTextCounts() {
        val messages = Analyzer.review(doc("## Migration", "We can roll back.")).findings.map { it.message }
        assertFalse(messages.contains("No rollback plan"))
        assertFalse(messages.contains("No migration plan section"))
    }

    @Test
    fun longTextIsClipped() {
        val finding =
            Analyzer.review(doc("## Success criteria", "- " + "x".repeat(500))).findings.first {
                it.rule ==
                    Rules.R06
            }
        assertTrue(finding.message.length < 200)
    }

    @Test
    fun windowsLineEndingsWork() {
        assertFalse(Rules.R04 in rules("# T\r\n## Risks\r\n- r\r\n"))
    }

    @Test
    fun sectionRangesNest() {
        val sections = Analyzer.review(doc("# T", "## A", "text", "### B", "## C")).sections
        assertEquals(listOf(6, 4, 4, 6), sections.map { it.endLine })
        assertEquals(listOf(1, 2, 3, 2), sections.map { it.level })
    }

    @Test
    fun trailingHashesAreStripped() {
        assertEquals(
            "Risks",
            Analyzer
                .review(doc("## Risks ##", "- r"))
                .sections
                .single()
                .heading,
        )
    }
}
