package christmastown.scheduling

object Main:

  def main(args: Array[String]): Unit =
    println("=== Sleigh Formation ===")
    for (r, i) <- ReindeerScheduler.formation(ReindeerScheduler.StandardTeam).zipWithIndex do
      val label = if i == 0 then " [LEAD]" else ""
      println(f"  Position ${i + 1}%d: ${r.name}%-10s (${r.speed}%.1f mph)$label")
