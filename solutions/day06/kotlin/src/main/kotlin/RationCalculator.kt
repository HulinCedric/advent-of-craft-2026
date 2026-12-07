import java.math.BigDecimal
import java.math.RoundingMode

private val CRAFTSPERSON_BASE = BigDecimal("3.0")
private val APPRENTICE_BASE = BigDecimal("2.0")
private val NIGHT_SHIFT_FACTOR = BigDecimal("1.5")
private val LOW_STOCK_RATIO = BigDecimal("0.30")
private val SURVIVAL_FLOOR_LITRES = BigDecimal("1.5")

fun dailyRationLitres(elf: Elf, workshop: Workshop, tank: Tank): Double {
    var ration = baseRation(elf)
    if (!isExemptFromCuts(workshop)) {
        ration = reducedForLowStock(ration, tank)
    }
    return ration.max(SURVIVAL_FLOOR_LITRES).setScale(1, RoundingMode.DOWN).toDouble()
}

private fun baseRation(elf: Elf): BigDecimal {
    val base = if (elf.role == Role.APPRENTICE) APPRENTICE_BASE else CRAFTSPERSON_BASE
    return if (elf.shift == Shift.NIGHT) base * NIGHT_SHIFT_FACTOR else base
}

private fun isExemptFromCuts(workshop: Workshop) = workshop.kind == WorkshopKind.FORGE

private fun reducedForLowStock(ration: BigDecimal, tank: Tank): BigDecimal {
    val threshold = tank.litresAt(LOW_STOCK_RATIO)
    val stock = tank.stockLitres.toBigDecimal()
    if (stock >= threshold) {
        return ration
    }
    return (ration * stock).divide(threshold, 6, RoundingMode.DOWN)
}
