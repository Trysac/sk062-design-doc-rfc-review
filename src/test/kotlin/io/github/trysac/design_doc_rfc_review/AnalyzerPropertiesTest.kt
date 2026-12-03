package io.github.trysac.design_doc_rfc_review

import net.jqwik.api.Assume
import net.jqwik.api.ForAll
import net.jqwik.api.Property
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

/** Property tests of the analyzer. */
class AnalyzerPropertiesTest {
    @Property
    fun reviewIsDeterministicWithLinesInRange(
        @ForAll text: String,
    ) {
        Assume.that(text.isNotBlank())
        val first = Analyzer.review(text)
        assertEquals(first, Analyzer.review(text))
        val max = text.split("\n").size
        assertTrue(first.findings.all { it.line in 1..max })
    }
}
