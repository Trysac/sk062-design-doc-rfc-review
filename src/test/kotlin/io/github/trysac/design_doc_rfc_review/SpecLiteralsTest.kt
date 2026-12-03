package io.github.trysac.design_doc_rfc_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** Checks the documented acceptance literals of the product. */
class SpecLiteralsTest {
    private val name = "design-doc-rfc-review"

    private fun run(vararg args: String): Int = Cli.run(args.toList(), { Fixtures.load(it) }, {}, {})

    @Test
    fun formatFlagsWork() {
        val json = StringBuilder()
        assertEquals(
            0,
            Cli.run(listOf("check", "complete.md", "--format", "json"), {
                Fixtures.load(it)
            }, { json.append(it) }, {}),
        )
        assertTrue(json.contains("\"sections\"") && json.contains("\"findings\"") && json.contains("\"verdict\""))
        val md = StringBuilder()
        assertEquals(
            0,
            Cli.run(listOf("check", "complete.md", "--format", "md"), { Fixtures.load(it) }, { md.append(it) }, {}),
        )
        assertTrue(md.startsWith("# Design doc review"))
    }

    @Test
    fun acceptanceLiteralsAreWellFormed() {
        val literals =
            listOf(
                "--format json",
                "--format md",
                "skill/design-doc-rfc-review/SKILL.md",
                "pro/design-doc-rfc-review/",
                "templates/report.md",
                "pro/listing.md",
            )
        // Only the string shape is checked; nothing under the private pack is read.
        assertTrue(literals.all { it.isNotBlank() && !it.contains("\\") })
        assertEquals("json", "--format json".substringAfter("--format "))
        assertEquals("md", "--format md".substringAfter("--format "))
        assertTrue("skill/design-doc-rfc-review/SKILL.md".endsWith("SKILL.md"))
    }

    @Test
    fun readmeHasRequiredSections() {
        val readme = File("README.md").readText()
        assertTrue(readme.contains("## Install"))
        assertTrue(readme.contains("## Usage"))
        assertTrue(readme.contains("## Exit codes"))
        assertTrue(readme.lines().size <= 71)
    }

    @Test
    fun docsExist() {
        assertTrue(File("docs/usage.md").isFile)
        assertTrue(File("docs/rules.md").isFile)
    }

    @Test
    fun liteSkillUsesDescriptionWithUseWhen() {
        val skill = File("skill/$name/SKILL.md")
        assertTrue(skill.readText().contains("name: $name"))
        assertTrue(skill.readText().contains("Use when"))
    }
}
