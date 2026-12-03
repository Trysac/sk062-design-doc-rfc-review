package io.github.trysac.design_doc_rfc_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Tests of the report renderers. */
class ReportTest {
    @Test
    fun jsonEscapesSpecialCharacters() {
        val finding = Finding("SK062-R01", 1, null, "say \"hi\"\n\tz\u0001")
        val out = Report.json("f.md", Review(listOf(Section("a", 2, 1, 1, "other")), listOf(finding), "ready"))
        assertTrue(out.contains("""say \"hi\"\n\tz\u0001"""))
        assertTrue(out.contains(""""section":null"""))
        assertTrue(out.endsWith("\n"))
    }

    @Test
    fun jsonEscapesCarriageReturnAndBackslash() {
        val out = Report.json("a\\b", Review(emptyList(), listOf(Finding("R", 1, "S", "a\rb")), "ready"))
        assertTrue(out.contains(""""file":"a\\b""""))
        assertTrue(out.contains("""a\rb"""))
        assertTrue(out.contains(""""section":"S""""))
    }

    @Test
    fun markdownWithoutFindings() {
        val out = Report.markdown("f.md", Review(emptyList(), emptyList(), "ready"))
        assertTrue(out.contains("No headings found."))
        assertTrue(out.contains("No findings."))
    }

    @Test
    fun markdownWithFindings() {
        val review =
            Review(
                listOf(Section("Risks", 2, 3, 4, "risks")),
                listOf(Finding("SK062-R04", 3, "Risks", "empty")),
                "not-ready",
            )
        val out = Report.markdown("f.md", review)
        assertEquals(
            "# Design doc review: f.md\n\nVerdict: not-ready\n\n## Sections\n\n- line 3: Risks (risks)\n\n" +
                "## Findings\n\n- SK062-R04 line 3: empty (section: Risks)\n",
            out,
        )
    }
}
