public static class RationCalculator
{
    private const decimal LitresPerShift = 3.0m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, int stockLitres)
    {
        var ration = ShiftRationFor(elf);

        if (stockLitres >= workshop.CapacityLitres * 0.3m) return ration;

        return ration * stockLitres / (workshop.CapacityLitres * 0.3m);
    }

    private static decimal ShiftRationFor(Elf elf)
    {
        if (elf.Shift == Shift.Night)
            return LitresPerShift * 1.5m;
        return LitresPerShift;
    }
}