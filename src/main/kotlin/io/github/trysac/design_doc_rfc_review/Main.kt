package io.github.trysac.design_doc_rfc_review

import kotlin.system.exitProcess

/** Entry point of the `rfcreview` command line tool. */
public fun main(args: Array<String>) {
    val code = Cli.run(args.toList(), { Cli.readFileSafely(it) }, { System.out.print(it) }, { System.err.print(it) })
    exitProcess(code)
}
