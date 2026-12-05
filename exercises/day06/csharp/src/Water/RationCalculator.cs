public static class RationCalculator
{
    private const decimal LitresPerShift = 3.0m;
    private const decimal LowStockShareOfTank = 0.3m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, int stockLitres)
    {
        var ration = ShiftRationFor(elf);

        var lowStockLitres = workshop.CapacityLitres * LowStockShareOfTank;

        if (stockLitres >= lowStockLitres) return ration;

        return ration * stockLitres / lowStockLitres;
    }

    private static decimal ShiftRationFor(Elf elf)
    {
        if (elf.Shift == Shift.Night)
            return LitresPerShift * 1.5m;
        return LitresPerShift;
    }
}