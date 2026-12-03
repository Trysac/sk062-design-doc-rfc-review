package io.github.trysac.design_doc_rfc_review

/** Line-based Markdown helpers. Patterns here are data only, never executed against analysed code. */
internal object Markdown {
    val HEADING = Regex("""^ {0,3}(#{1,6})\s+(.+?)\s*$""")
    val ITEM = Regex("""^(\s*)([-*+]|\d+[.)])\s+(.*)$""")

    private val KINDS =
        listOf(
            "open_questions" to Regex("""(?i)open questions?|unresolved|\bquestions\b"""),
            "success" to Regex("""(?i)success|\bmetrics?\b|acceptance|criteria|measur"""),
            "risks" to Regex("""(?i)risk|drawback|concern|threat"""),
            "alternatives" to Regex("""(?i)alternative|\boptions?\b|considered"""),
            "migration" to
                Regex(
                    """(?i)migrat|rollout|roll-out|transition|upgrade|cutover|roll-?back|roll back|revert|back out""",
                ),
            "problem" to Regex("""(?i)problem|motivation|background|context|\bgoals?\b|objective|overview|summary"""),
        )

    fun fencedMask(lines: List<String>): List<Boolean> {
        var open = false
        return lines.map { line ->
            val t = line.trimStart()
            if (t.startsWith("```") || t.startsWith("~~~")) {
                open = !open
                true
            } else {
                open
            }
        }
    }

    fun kindOf(title: String): String = KINDS.firstOrNull { it.second.containsMatchIn(title) }?.first ?: "other"

    fun parseSections(
        lines: List<String>,
        fenced: List<Boolean>,
    ): List<Section> {
        val heads =
            lines.indices
                .filter { !fenced[it] }
                .mapNotNull { i ->
                    HEADING.matchEntire(lines[i])?.let {
                        Triple(i + 1, it.groupValues[1].length, it.groupValues[2].trimEnd('#').trim())
                    }
                }
        return heads.mapIndexed { idx, h ->
            val next = heads.subList(idx + 1, heads.size).firstOrNull { it.second <= h.second }
            Section(h.third, h.second, h.first, (next?.first ?: (lines.size + 1)) - 1, kindOf(h.third))
        }
    }
}

/** A parsed document: its lines, which of them are inside code fences, and its sections. */
internal class Doc(
    val lines: List<String>,
    val fenced: List<Boolean>,
    val sections: List<Section>,
) {
    fun first(kind: String): Section? = sections.firstOrNull { it.kind == kind }

    /** Non-blank, non-heading, non-fenced lines of [section] with their one-based numbers. */
    fun body(section: Section): List<Pair<Int, String>> =
        (section.line + 1..section.endLine)
            .filter { n ->
                !fenced[n - 1] && lines[n - 1].isNotBlank() && Markdown.HEADING.matchEntire(lines[n - 1]) == null
            }.map { it to lines[it - 1] }
}
