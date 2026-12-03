package io.github.trysac.design_doc_rfc_review

/** The rule checks; each returns the findings of one or two rules. */
internal object Checks {
    private const val DOC_LINE = 1
    private const val CLIP = 80
    private const val MIN_ALTERNATIVES = 2
    private const val ITEM_TEXT_GROUP = 3
    private val REASON =
        Regex(
            """(?i)\b(reject(ed)?|discard(ed)?|because|since|why not|downsides?|drawbacks?""" +
                """|not chosen|ruled out|rationale)\b""",
        )
    private val CHOSEN = Regex("""(?i)(?<!not )\b(chosen|selected|recommended|preferred|proposed)\b""")
    private val OWNER = Regex("""(?i)(@[\w.-]+|\b(owner|dri|assignee)\s*[:=-]\s*\S+)""")
    private val NONE = Regex("""(?i)(none|n/a|no open questions)\.?""")
    private val DIGIT = Regex("""\d""")
    private val MIGRATION = Regex("""(?i)migrat|rollout|roll-out|cutover|transition plan|upgrade (plan|path)""")
    private val ROLLBACK = Regex("""(?i)roll-?back|roll back|revert|back out""")
    private val ROLLBACK_HEADING = Regex("""(?i)roll-?back|roll back|revert|back out""")
    private val NEGATED_ROLLBACK =
        Regex(
            """(?i)\b(no|not|never|without|won't|cannot|can't|nor)\b[^.]{0,25}""" +
                """\b(roll-?back|roll back|revert|back out)""",
        )

    private data class Block(
        val line: Int,
        val name: String,
        val text: String,
    )

    fun clip(s: String): String = if (s.length > CLIP) s.take(CLIP) + "..." else s

    fun problem(doc: Doc): List<Finding> {
        val sec =
            doc.first("problem")
                ?: return listOf(
                    Finding(Rules.R01, DOC_LINE, null, "No problem section (expected a heading such as Problem)"),
                )
        return if (doc.body(sec).isEmpty()) {
            listOf(Finding(Rules.R01, sec.line, sec.heading, "The problem section is empty"))
        } else {
            emptyList()
        }
    }

    fun alternatives(doc: Doc): List<Finding> {
        val sec =
            doc.first("alternatives")
                ?: return listOf(
                    Finding(
                        Rules.R02,
                        DOC_LINE,
                        null,
                        "No alternatives section; at least $MIN_ALTERNATIVES alternatives are required",
                    ),
                )
        val alts = alternativeBlocks(doc, sec)
        val out = mutableListOf<Finding>()
        if (alts.size < MIN_ALTERNATIVES) {
            out +=
                Finding(
                    Rules.R02,
                    sec.line,
                    sec.heading,
                    "Found ${alts.size} alternative(s); at least $MIN_ALTERNATIVES are required",
                )
        }
        for ((index, alt) in alts.withIndex()) {
            val chosen = index == 0 && CHOSEN.containsMatchIn(alt.text)
            if (!chosen && !REASON.containsMatchIn(alt.text)) {
                out +=
                    Finding(
                        Rules.R03,
                        alt.line,
                        sec.heading,
                        "Alternative '${clip(alt.name)}' has no reason for rejection",
                    )
            }
        }
        return out
    }

    fun risks(doc: Doc): List<Finding> {
        val sec = doc.first("risks") ?: return listOf(Finding(Rules.R04, DOC_LINE, null, "No risks section"))
        return if (doc.body(sec).isEmpty()) {
            listOf(Finding(Rules.R04, sec.line, sec.heading, "The risks section is empty"))
        } else {
            emptyList()
        }
    }

    fun migration(doc: Doc): List<Finding> {
        val out = mutableListOf<Finding>()
        if (doc.sections.none { MIGRATION.containsMatchIn(it.heading) }) {
            out += Finding(Rules.R05, DOC_LINE, null, "No migration plan section")
        }
        val migrationSections = doc.sections.filter { MIGRATION.containsMatchIn(it.heading) }
        val inMigration =
            migrationSections.any { m ->
                doc.sections
                    .filter { it.line >= m.line && it.line <= m.endLine }
                    .any { s -> doc.body(s).any { isRollbackSentence(it.second) } }
            }
        val rollback = inMigration || doc.sections.any { ROLLBACK_HEADING.containsMatchIn(it.heading) }
        if (!rollback) {
            out += Finding(Rules.R05, DOC_LINE, null, "No rollback plan")
        }
        return out
    }

    private fun isRollbackSentence(text: String): Boolean =
        ROLLBACK.containsMatchIn(text) && !NEGATED_ROLLBACK.containsMatchIn(text)

    fun success(doc: Doc): List<Finding> {
        val sec =
            doc.first("success")
                ?: return listOf(Finding(Rules.R06, DOC_LINE, null, "No success criteria section"))
        val items = blocks(doc, sec, true)
        return if (items.isEmpty()) {
            listOf(Finding(Rules.R06, sec.line, sec.heading, "The success criteria section is empty"))
        } else {
            items
                .filter { !DIGIT.containsMatchIn(it.text) }
                .map {
                    Finding(
                        Rules.R06,
                        it.line,
                        sec.heading,
                        "Success criterion is not measurable (no number): '${clip(it.name)}'",
                    )
                }
        }
    }

    fun openQuestions(doc: Doc): List<Finding> {
        val sec = doc.first("open_questions") ?: return emptyList()
        return blocks(doc, sec, true)
            .filter { !NONE.matches(it.name.trim()) && !OWNER.containsMatchIn(it.text) }
            .map { Finding(Rules.R07, it.line, sec.heading, "Open question has no owner: '${clip(it.name)}'") }
    }

    private fun alternativeBlocks(
        doc: Doc,
        sec: Section,
    ): List<Block> {
        val children = doc.sections.filter { it.line > sec.line && it.line <= sec.endLine }
        if (children.isEmpty()) {
            return blocks(doc, sec, false)
        }
        val top = children.minOf { it.level }
        return children.filter { it.level == top }.map { child ->
            Block(
                child.line,
                child.heading,
                child.heading + " " + doc.body(child).joinToString(" ") { it.second.trim() },
            )
        }
    }

    /** Top-level list items with their continuation lines; with [paragraphs] and no items, each line is a block. */
    private fun blocks(
        doc: Doc,
        sec: Section,
        paragraphs: Boolean,
    ): List<Block> {
        val body = doc.body(sec)
        val hasItems =
            body.any {
                val m = Markdown.ITEM.matchEntire(it.second)
                m != null && m.groupValues[1].isEmpty()
            }
        if (!hasItems) {
            return if (paragraphs) body.map { Block(it.first, it.second.trim(), it.second.trim()) } else emptyList()
        }
        val result = mutableListOf<Block>()
        for ((n, t) in body) {
            val m = Markdown.ITEM.matchEntire(t)
            if (m != null && m.groupValues[1].isEmpty()) {
                val content = m.groupValues[ITEM_TEXT_GROUP]
                result += Block(n, content, content)
            } else if (result.isNotEmpty()) {
                val last = result.removeAt(result.lastIndex)
                result += last.copy(text = last.text + " " + t.trim())
            }
        }
        return result
    }
}
