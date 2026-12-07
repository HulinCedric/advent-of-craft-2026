import java.util.Locale
import scala.util.boundary
import scala.util.boundary.break

/** Usage: ration <elf name> <workshop stock in litres>. Prints the ration, or a line starting with ERROR. */
object RationCli:
  def run(args: Seq[String], out: Appendable): Int = boundary:
    def fail(message: String): Int =
      out.append(s"ERROR: $message\n")
      1

    if args.length != 2 then break(fail("usage: ration <elf name> <workshop stock in litres>"))
    val roster = Roster.load()
    val elf = roster.elves.find(_.name.equalsIgnoreCase(args(0))) match
      case Some(elf) => elf
      case None => break(fail(s"unknown elf ${args(0)}"))
    try
      val workshop = roster.workshops(elf.workshop)
      val tank = Tank(workshop.capacityLitres, args(1).toInt)
      val ration = RationCalculator.dailyRationLitres(elf, workshop, tank)
      out.append(String.format(Locale.ROOT, "%.1f", Double.box(ration))).append('\n')
      0
    catch case e: IllegalArgumentException => fail(e.getMessage)
