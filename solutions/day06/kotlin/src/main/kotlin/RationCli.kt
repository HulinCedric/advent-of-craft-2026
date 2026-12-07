import java.io.File
import java.util.Locale

/** Usage: ration <elf name> <workshop stock in litres>. Prints the ration, or a line starting with ERROR. */
fun runRation(args: List<String>, out: Appendable): Int {
    fun fail(message: String): Int {
        out.append("ERROR: $message\n")
        return 1
    }

    if (args.size != 2) return fail("usage: ration <elf name> <workshop stock in litres>")
    val elves = rows("elves.csv").map { (name, workshop, role, shift) ->
        Elf(name, workshop, Role.valueOf(role), Shift.valueOf(shift))
    }
    val elf = elves.firstOrNull { it.name.equals(args[0], ignoreCase = true) }
        ?: return fail("unknown elf ${args[0]}")
    val workshops = rows("workshops.csv").map { (name, kind, capacity) ->
        Workshop(name, WorkshopKind.valueOf(kind), capacity.toInt())
    }
    return try {
        val workshop = workshops.first { it.name == elf.workshop }
        val tank = Tank(workshop.capacityLitres, args[1].toInt())
        val ration = dailyRationLitres(elf, workshop, tank)
        out.append(String.format(Locale.ROOT, "%.1f", ration)).append('\n')
        0
    } catch (e: IllegalArgumentException) {
        fail(e.message.orEmpty())
    }
}

private fun rows(file: String) = File("data/$file").readLines().drop(1).map { it.split(',') }
