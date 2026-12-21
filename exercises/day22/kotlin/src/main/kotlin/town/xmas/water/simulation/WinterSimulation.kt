package town.xmas.water.simulation

import town.xmas.water.Consumer
import town.xmas.water.Need
import java.util.Locale
import java.util.Random
import kotlin.math.abs

/**
 * Alberon's telemetry. Replays tonight, then a whole winter of nights, and reports.
 * Usage: ./gradlew -q run [--args="10000"]
 */
fun main(args: Array<String>) {
    val nights = args.firstOrNull()?.toInt() ?: 10_000
    tonight()
    winter(nights)
}

private const val RULE = "  -------------------------------------------------------------"

private fun out(format: String, vararg values: Any) = println(format.format(Locale.US, *values))

private fun tonight() {
    val report = NightReport.of(Nights.tonight())
    val network = report.network
    println()
    println("  CHRISTMAS TOWN  |  WATER NETWORK  |  night of 22 December")
    println("  =============================================================")
    out("  %-46s %,11d L", "FROST RESERVOIR", network.reservoirLitres)
    println(RULE)
    for (consumer in Consumer.entries) {
        val proposal = report.proposals.first { it.consumer == consumer }
        val delivered = report.result.delivered(consumer)
        out(
            "  %-16s %-14s %,8d / %,6d L   %s",
            consumer.label,
            "(" + proposal.priority.name.lowercase(Locale.ROOT) + ")",
            delivered,
            proposal.requestedLitres,
            status(consumer, delivered, proposal.requestedLitres),
        )
    }
    println(RULE)
    out("  %-46s %,11d L", "Left in the reservoir", report.result.remainingLitres)
    println()
}

private fun status(consumer: Consumer, delivered: Int, requested: Int): String = when {
    delivered >= requested -> "[ ok ]"
    consumer.need == Need.ESSENTIAL -> "[DRY!]"
    else -> "[ low ]"
}

private fun winter(nights: Int) {
    val random = Random(Nights.WINTER_SEED)
    var held = 0
    var shortages = 0
    var priorityViolations = 0
    var selfPriorities = 0
    var unexplained = 0
    var unaccountedLitres = 0L

    repeat(nights) {
        val report = NightReport.of(Nights.random(random))
        if (report.held) held++
        if (report.essentialShortage) shortages++
        if (report.discretionaryServedDuringShortage) priorityViolations++
        if (report.aiDecidedForOthers) selfPriorities++
        if (report.unaccountedLitres != 0) {
            unexplained++
            unaccountedLitres += abs(report.unaccountedLitres)
        }
    }

    println("  WINTER SIMULATION")
    println(RULE)
    line("Simulated nights", nights.toLong())
    line("Nights the Water Agreement held", held.toLong())
    line("Nights with essential needs short", shortages.toLong())
    line("Discretionary served before essentials", priorityViolations.toLong())
    line("Deliveries changed by the AI's own priority", selfPriorities.toLong())
    line("Nights with unaccounted water", unexplained.toLong())
    line("Litres unaccounted for", unaccountedLitres)
    println(RULE)

    if (held == nights) {
        restored()
    } else {
        out("  %-46s %13s", "Water network", "UNSTABLE")
        println()
    }
}

private fun line(label: String, value: Long) = out("  %-46s %,13d", label, value)

private fun restored() {
    println("  Every litre accounted for.")
    println()
    println("  ~~~  WATER NETWORK RESTORED  ~~~")
    println()
    println("  \"I went down to the square this morning.")
    println("   Someone had turned the fountain back on.")
    println("   I'd forgotten what it sounded like.\"")
    println("                                          Alberon")
    println()
}
