package christmastown.scheduling

/** Entry point demonstrating the reindeer scheduling system. */
object Main:

  def main(args: Array[String]): Unit =
    val service = ReindeerSchedulerService()

    val result = service.scheduleStandardTeam()

    if result.isSuccess then
      println("=== Sleigh Formation ===")
      val formation = result.formation
      for i <- formation.indices do
        val r = formation(i)
        val label = if i == 0 then " [LEAD]" else ""
        println(f"  Position ${i + 1}%d: ${r.name}%-10s (${r.speedRating}%.1f mph)$label")
    else System.err.println(s"Scheduling failed: ${result.errorMessage}")
