package io.github.trysac.design_doc_rfc_review

/** Renders a [Review] as JSON or Markdown. */
public object Report {
    private val BACKSLASH: Char = 92.toChar()
    private const val RADIX = 16
    private const val UNICODE_WIDTH = 4
    private const val FIRST_PRINTABLE = ' '

    /** Renders [review] of [file] as one line of JSON ending with a newline. */
    public fun json(
        file: String,
        review: Review,
    ): String {
        val sections =
            review.sections.joinToString(",") { s ->
                """{"heading":${quote(s.heading)},"level":${s.level},"line":${s.line},""" +
                    """"end_line":${s.endLine},"kind":${quote(s.kind)}}"""
            }
        val findings =
            review.findings.joinToString(",") { f ->
                val section = f.section?.let { quote(it) } ?: "null"
                """{"rule":${quote(f.rule)},"line":${f.line},"section":$section,"message":${quote(f.message)}}"""
            }
        return """{"file":${quote(file)},"verdict":${quote(review.verdict)},""" +
            """"sections":[$sections],"findings":[$findings]}""" + "\n"
    }

    /** Renders [review] of [file] as Markdown. */
    public fun markdown(
        file: String,
        review: Review,
    ): String =
        buildString {
            append("# Design doc review: ").append(file).append("\n\n")
            append("Verdict: ").append(review.verdict).append("\n\n")
            append("## Sections\n\n")
            if (review.sections.isEmpty()) {
                append("No headings found.\n")
            }
            review.sections.forEach { append("- line ${it.line}: ${it.heading} (${it.kind})\n") }
            append("\n## Findings\n\n")
            if (review.findings.isEmpty()) {
                append("No findings.\n")
            }
            review.findings.forEach { f ->
                append("- ${f.rule} line ${f.line}: ${f.message}")
                f.section?.let { append(" (section: $it)") }
                append("\n")
            }
        }

    private fun quote(s: String): String =
        buildString {
            append('"')
            for (c in s) {
                when {
                    c == '"' || c == BACKSLASH -> {
                        append(BACKSLASH).append(c)
                    }

                    c == '\n' -> {
                        append(BACKSLASH).append('n')
                    }

                    c == '\r' -> {
                        append(BACKSLASH).append('r')
                    }

                    c == '\t' -> {
                        append(BACKSLASH).append('t')
                    }

                    c < FIRST_PRINTABLE -> {
                        append(
                            BACKSLASH,
                        ).append('u').append(c.code.toString(RADIX).padStart(UNICODE_WIDTH, '0'))
                    }

                    else -> {
                        append(c)
                    }
                }
            }
            append('"')
        }
}
