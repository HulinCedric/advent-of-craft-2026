public static class RationCalculator
{
    private const decimal LitresPerShift = 3.0m;
    private const decimal LowStockShareOfTank = 0.3m;
    private const decimal NightBonus = 0.5m;
    private const decimal MedicalMinimumLitres = 1.5m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, int stockLitres)
    {
        var normalRation = NormalRationFor(elf);

        if (IsExemptFromTheReduction(workshop)) return normalRation;

        var lowStockLitres = workshop.CapacityLitres * LowStockShareOfTank;
        if (stockLitres >= lowStockLitres) return normalRation;

        var reducedRation = normalRation * stockLitres / lowStockLitres;

        return NeverBelowTheMedicalMinimum(reducedRation);
    }

    private static bool IsExemptFromTheReduction(Workshop workshop)
        => workshop.Kind is WorkshopKind.Forge;

    private static decimal NeverBelowTheMedicalMinimum(decimal ration)
        => Math.Max(MedicalMinimumLitres, ration);

    private static decimal NormalRationFor(Elf elf)
        => elf.Shift is Shift.Night
            ? LitresPerShift * (1 + NightBonus)
            : LitresPerShift;
}
