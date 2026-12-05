public static class RationCalculator
{
    const decimal LitresPerShift = 3.0m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, int stockLitres) => LitresPerShift;
}
