package io.github.trysac.design_doc_rfc_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.nio.file.Path

/** End-to-end tests of the command line front end. */
class CliTest {
    private class Result(
        val code: Int,
        val out: String,
        val err: String,
    )

    private fun run(vararg args: String): Result {
        val out = StringBuilder()
        val err = StringBuilder()
        val code = Cli.run(args.toList(), { Fixtures.load(it) }, { out.append(it) }, { err.append(it) })
        return Result(code, out.toString(), err.toString())
    }

    @Test
    fun completeDocumentExitsZero() {
        val result = run("check", "complete.md")
        assertEquals(0, result.code)
        assertTrue(result.out.contains(""""findings":[]"""))
        assertTrue(result.out.contains(""""verdict":"ready""""))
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
    fun plantedGapExitsOneInBothFormats(
        file: String,
        rule: String,
    ) {
        val json = run("check", file, "--format", "json")
        assertEquals(1, json.code)
        assertTrue(json.out.contains(rule))
        val md = run("check", file, "--format", "md")
        assertEquals(1, md.code)
        assertTrue(md.out.contains(rule))
        assertFalse(run("check", "complete.md", "--format", "md").out.contains(rule))
    }

    @Test
    fun lineReferencesAppearInJson() {
        assertTrue(run("check", "vague.md").out.contains(""""line":14"""))
    }

    @Test
    fun outputIsIdenticalAcrossRuns() {
        assertEquals(run("check", "no-owner.md").out, run("check", "no-owner.md").out)
        assertEquals(run("check", "vague.md", "--format", "md").out, run("check", "vague.md", "--format", "md").out)
    }

    @Test
    fun reorderedHeadingsExitZero() {
        assertEquals(0, run("check", "reordered.md").code)
    }

    @Test
    fun emptyFileExitsTwo() {
        val result = run("check", "empty.md")
        assertEquals(2, result.code)
        assertTrue(result.err.contains("empty_input"))
    }

    @Test
    fun usageErrorsExitTwo() {
        val cases =
            listOf(
                emptyList(),
                listOf("bogus"),
                listOf("check"),
                listOf("check", "a.md", "b.md"),
                listOf("check", "a.md", "--format"),
                listOf("check", "a.md", "--format", "xml"),
                listOf("check", "a.md", "--verbose"),
                listOf("rules", "x"),
                listOf("template", "x"),
            )
        for (args in cases) {
            val result = run(*args.toTypedArray())
            assertEquals(2, result.code, args.toString())
            assertTrue(result.err.contains("usage"))
        }
    }

    @Test
    fun rulesListsEveryRule() {
        val result = run("rules")
        assertEquals(0, result.code)
        Rules.all.forEach { assertTrue(result.out.contains(it.id)) }
    }

    @Test
    fun helpExitsZero() {
        assertEquals(0, run("--help").code)
        assertEquals(0, run("-h").code)
    }

    @Test
    fun templatePassesItsOwnReview() {
        val template = run("template")
        assertEquals(0, template.code)
        assertTrue(template.out.contains("## Success criteria"))
        val code = Cli.run(listOf("check", "t.md"), { Templates.RFC }, {}, {})
        assertEquals(0, code)
    }

    @Test
    fun readFileSafelyReadsAndRejects(
        @TempDir dir: Path,
    ) {
        val file = dir.resolve("d.md")
        file.toFile().writeText("# T\n")
        assertEquals("# T\n", Cli.readFileSafely(file.toString()))
        val error = assertThrows<RfcReviewException> { Cli.readFileSafely(dir.resolve("missing.md").toString()) }
        assertEquals("io", error.code)
    }
}
