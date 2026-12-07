object RationCalculator:
  private val CraftspersonBase = BigDecimal("3.0")
  private val ApprenticeBase = BigDecimal("2.0")
  private val NightShiftFactor = BigDecimal("1.5")
  private val LowStockRatio = BigDecimal("0.30")
  private val SurvivalFloorLitres = BigDecimal("1.5")

  def dailyRationLitres(elf: Elf, workshop: Workshop, tank: Tank): Double =
    val ration =
      if isExemptFromCuts(workshop) then baseRation(elf)
      else reducedForLowStock(baseRation(elf), tank)
    ration.max(SurvivalFloorLitres).setScale(1, BigDecimal.RoundingMode.DOWN).toDouble

  private def baseRation(elf: Elf): BigDecimal =
    val base = if elf.role == Role.APPRENTICE then ApprenticeBase else CraftspersonBase
    if elf.shift == Shift.NIGHT then base * NightShiftFactor else base

  private def isExemptFromCuts(workshop: Workshop): Boolean = workshop.kind == WorkshopKind.FORGE

  private def reducedForLowStock(ration: BigDecimal, tank: Tank): BigDecimal =
    val threshold = tank.litresAt(LowStockRatio)
    val stock = BigDecimal(tank.stockLitres)
    if stock >= threshold then ration
    else ration * stock / threshold
