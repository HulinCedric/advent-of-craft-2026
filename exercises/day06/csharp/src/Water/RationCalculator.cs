public static class RationCalculator
{
    private const decimal LitresPerShift = 3.0m;
    private const decimal LowStockShareOfTank = 0.3m;
    private const decimal NightShiftBonus = 1.5m;
    private const decimal MinimumRationLitres = 1.5m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, int stockLitres)
    {
        var ration = ShiftRationFor(elf);

        if (workshop.Kind is WorkshopKind.Forge) return ration;
        
        var lowStockLitres = workshop.CapacityLitres * LowStockShareOfTank;

        if (stockLitres >= lowStockLitres) return ration;

        var reducedRation = ration * stockLitres / lowStockLitres;
        
        return ApplyMedicalRecommendation(reducedRation);
    }

    private static decimal ApplyMedicalRecommendation(decimal ration)
        => Math.Max(MinimumRationLitres, ration);

    private static decimal ShiftRationFor(Elf elf)
        => elf.Shift is Shift.Night
            ? LitresPerShift * NightShiftBonus
            : LitresPerShift;
}