public static class RationCalculator
{
    private const decimal CraftspersonBase = 3.0m;
    private const decimal ApprenticeBase = 2.0m;
    private const decimal NightShiftFactor = 1.5m;
    private const decimal LowStockRatio = 0.30m;
    private const decimal SurvivalFloorLitres = 1.5m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, Tank tank)
    {
        var ration = BaseRation(elf);
        if (!IsExemptFromCuts(workshop))
            ration = ReducedForLowStock(ration, tank);
        return decimal.Round(Math.Max(SurvivalFloorLitres, ration), 1, MidpointRounding.ToZero);
    }

    private static decimal BaseRation(Elf elf)
    {
        var baseRation = elf.Role == Role.Apprentice ? ApprenticeBase : CraftspersonBase;
        return elf.Shift == Shift.Night ? baseRation * NightShiftFactor : baseRation;
    }

    private static bool IsExemptFromCuts(Workshop workshop) => workshop.Kind == WorkshopKind.Forge;

    private static decimal ReducedForLowStock(decimal ration, Tank tank)
    {
        var threshold = tank.LitresAt(LowStockRatio);
        return tank.StockLitres < threshold ? ration * tank.StockLitres / threshold : ration;
    }
}
