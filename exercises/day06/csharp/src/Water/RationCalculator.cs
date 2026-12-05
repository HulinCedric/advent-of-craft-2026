public static class RationCalculator
{
    private const decimal LitresPerShift = 3.0m;
    private const decimal NightBonus = 0.5m;
    private const decimal MedicalMinimumLitres = 1.5m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, int stockLitres)
    {
        var normalRation = NormalRationFor(elf);
        var tank = new Tank(workshop.CapacityLitres, stockLitres);

        if (IsExemptFromTheReduction(workshop) || !tank.IsLow) return normalRation;

        var reducedRation = tank.ReduceInProportion(normalRation);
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
