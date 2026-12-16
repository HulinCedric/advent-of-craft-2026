package town

import java.io.File
import town.archive.Report
import town.history.LedgerExport

fun main(args: Array<String>) {
    val options = args.toMutableList()
    val ledger = options.remove("--ledger")
    require(options.size == 1) { "Use watchmaker <file> or \"<report>\", optionally with --ledger" }
    val source = options.single()
    val lines = if ("|" in source) listOf(source) else File(source).readLines()
    lines.filterNot { it.isBlank() || it.startsWith("#") }.forEach { line ->
        val report = Report.parse(line)
        println("${report.id}  ${report.station}  ${report.replay()}")
        if (ledger) LedgerExport.write(report.run().ledger(), System.out)
    }
}
