package io.github.trysac.design_doc_rfc_review

import java.io.File
import java.io.IOException

/** Command line front end: `check <file.md> [--format json|md]`, `template`, `rules`. */
public object Cli {
    /** Exit code when the document has no findings. */
    public const val EXIT_OK: Int = 0

    /** Exit code when the document has findings. */
    public const val EXIT_FINDINGS: Int = 1

    /** Exit code for a usage or input error. */
    public const val EXIT_USAGE: Int = 2

    private const val USAGE = "usage: rfcreview check <file.md> [--format json|md] | template | rules"
    private const val BYTES_PER_CHAR = 4L
    private const val NAME_CLIP = 80
    private val FORMATS = setOf("json", "md")

    /**
     * Runs the CLI with [args]. [readFile] loads a document by path; output goes to [stdout] and errors to
     * [stderr]. Returns the process exit code.
     */
    public fun run(
        args: List<String>,
        readFile: (String) -> String,
        stdout: (String) -> Unit,
        stderr: (String) -> Unit,
    ): Int =
        try {
            dispatch(args, readFile, stdout)
        } catch (e: RfcReviewException) {
            stderr("error [${e.code}]: ${e.message}\n")
            EXIT_USAGE
        }

    /** Reads [path] as UTF-8 text, refusing missing or oversized files with an [RfcReviewException]. */
    public fun readFileSafely(path: String): String {
        val file = File(path)
        if (!file.isFile) {
            ioFail(path, null)
        }
        if (file.length() > Analyzer.MAX_CHARS * BYTES_PER_CHAR) {
            throw RfcReviewException("input_too_large", "The file is too large")
        }
        return try {
            file.readText()
        } catch (e: IOException) {
            ioFail(path, e)
        }
    }

    private fun ioFail(
        path: String,
        cause: Throwable?,
    ): Nothing = throw RfcReviewException("io", "Cannot read file: ${path.take(NAME_CLIP)}", cause)

    private fun fail(message: String): Nothing = throw usage(message)

    private fun usage(message: String): RfcReviewException = RfcReviewException("usage", "$message ($USAGE)")

    private fun dispatch(
        args: List<String>,
        readFile: (String) -> String,
        stdout: (String) -> Unit,
    ): Int {
        val command = args.firstOrNull() ?: throw usage("Missing command")
        val rest = args.drop(1)
        return when (command) {
            "check" -> {
                check(rest, readFile, stdout)
            }

            "template" -> {
                noArgs(rest)
                stdout(Templates.RFC)
                EXIT_OK
            }

            "rules" -> {
                noArgs(rest)
                stdout(Rules.all.joinToString("\n", postfix = "\n") { "${it.id}  ${it.title}" })
                EXIT_OK
            }

            "--help", "-h" -> {
                stdout(USAGE + "\n")
                EXIT_OK
            }

            else -> {
                throw usage("Unknown command: ${command.take(NAME_CLIP)}")
            }
        }
    }

    private fun noArgs(rest: List<String>) {
        if (rest.isNotEmpty()) {
            throw usage("Unexpected argument")
        }
    }

    private fun check(
        rest: List<String>,
        readFile: (String) -> String,
        stdout: (String) -> Unit,
    ): Int {
        var file: String? = null
        var format = "json"
        var i = 0
        while (i < rest.size) {
            val arg = rest[i]
            when {
                arg == "--format" -> {
                    format = rest.getOrNull(i + 1) ?: fail("--format needs a value")
                    i++
                }

                arg.startsWith("--") -> {
                    fail("Unknown option: ${arg.take(NAME_CLIP)}")
                }

                file == null -> {
                    file = arg
                }

                else -> {
                    fail("Unexpected argument")
                }
            }
            i++
        }
        if (format !in FORMATS) {
            fail("Unsupported format: ${format.take(NAME_CLIP)}")
        }
        val path = file ?: fail("Missing file")
        val review = Analyzer.review(readFile(path))
        stdout(if (format == "json") Report.json(path, review) else Report.markdown(path, review))
        return if (review.findings.isEmpty()) EXIT_OK else EXIT_FINDINGS
    }
}
