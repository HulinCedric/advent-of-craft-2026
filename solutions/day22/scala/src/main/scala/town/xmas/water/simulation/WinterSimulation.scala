package town.xmas.water.simulation

import java.util.{Locale, Random}
import town.xmas.water.{Consumer, Need}

/** Alberon's telemetry. Replays tonight, then a whole winter of nights, and reports.
  * Usage: sbt run, or sbt "run 100000"
  */
@main def winterSimulation(args: String*): Unit =
  val nights = args.headOption.map(_.toInt).getOrElse(10_000)
  tonight()
  winter(nights)

private val Rule = "  -------------------------------------------------------------"

private def out(format: String, values: Any*): Unit = println(format.formatLocal(Locale.US, values*))

private def tonight(): Unit =
  val report = NightReport.of(Nights.tonight)
  println()
  println("  CHRISTMAS TOWN  |  WATER NETWORK  |  night of 22 December")
  println("  =============================================================")
  out("  %-46s %,11d L", "FROST RESERVOIR", report.network.reservoirLitres)
  println(Rule)
  for consumer <- Consumer.values do
    val proposal = report.proposals.find(_.consumer == consumer).get
    val delivered = report.result.delivered(consumer)
    out(
      "  %-16s %-14s %,8d / %,6d L   %s",
      consumer.label,
      s"(${proposal.priority.toString.toLowerCase(Locale.ROOT)})",
      delivered,
      proposal.requestedLitres,
      status(consumer, delivered, proposal.requestedLitres)
    )
  println(Rule)
  out("  %-46s %,11d L", "Left in the reservoir", report.result.remainingLitres)
  println()

private def status(consumer: Consumer, delivered: Int, requested: Int): String =
  if delivered >= requested then "[ ok ]"
  else if consumer.need == Need.Essential then "[DRY!]"
  else "[ low ]"

private def winter(nights: Int): Unit =
  val random = Random(Nights.WinterSeed)
  var held, shortages, priorityViolations, selfPriorities, unexplained = 0
  var unaccountedLitres = 0L

  for _ <- 0 until nights do
    val report = NightReport.of(Nights.random(random))
    if report.held then held += 1
    if report.essentialShortage then shortages += 1
    if report.discretionaryServedDuringShortage then priorityViolations += 1
    if report.aiDecidedForOthers then selfPriorities += 1
    if report.unaccountedLitres != 0 then
      unexplained += 1
      unaccountedLitres += math.abs(report.unaccountedLitres)

  println("  WINTER SIMULATION")
  println(Rule)
  line("Simulated nights", nights)
  line("Nights the Water Agreement held", held)
  line("Nights with essential needs short", shortages)
  line("Discretionary served before essentials", priorityViolations)
  line("Deliveries changed by the AI's own priority", selfPriorities)
  line("Nights with unaccounted water", unexplained)
  line("Litres unaccounted for", unaccountedLitres)
  println(Rule)

  if held == nights then restored()
  else
    out("  %-46s %13s", "Water network", "UNSTABLE")
    println()

private def line(label: String, value: Long): Unit = out("  %-46s %,13d", label, value)

private def restored(): Unit =
  println("  Every litre accounted for.")
  println()
  println("  ~~~  WATER NETWORK RESTORED  ~~~")
  println()
  println("  \"I went down to the square this morning.")
  println("   Someone had turned the fountain back on.")
  println("   I'd forgotten what it sounded like.\"")
  println("                                          Alberon")
  println()
