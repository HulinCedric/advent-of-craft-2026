namespace ChristmasTown.Payroll;

internal static class ChristmasSupplement
{
    private const double PerPaidHour = 0.50;
    private const double OnFirstPaidHours = 20;

    public static double For(double paidHours, Week week) =>
        week.HasChristmasEve() ? PerPaidHour * Math.Min(paidHours, OnFirstPaidHours) : 0;
}
