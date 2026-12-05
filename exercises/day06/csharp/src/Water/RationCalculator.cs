public static class RationCalculator
{
    private const decimal LitresPerShift = 3.0m;
    private const decimal LowStockShareOfTank = 0.3m;
    private const decimal NightShiftBonus = 1.5m;
    private const decimal MinimumRationLitres = 1.5m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, int stockLitres)
    {
        var normalRation = NormalRationFor(elf);

        if (workshop.Kind is WorkshopKind.Forge) return normalRation;

        var lowStockLitres = workshop.CapacityLitres * LowStockShareOfTank;
        if (stockLitres >= lowStockLitres) return normalRation;

        var reducedRation = normalRation * stockLitres / lowStockLitres;

        return ApplyMedicalRecommendation(reducedRation);
    }

    private static decimal ApplyMedicalRecommendation(decimal ration)
        => Math.Max(MinimumRationLitres, ration);

    private static decimal NormalRationFor(Elf elf)
        => elf.Shift is Shift.Night
            ? LitresPerShift * NightShiftBonus
            : LitresPerShift;
}
