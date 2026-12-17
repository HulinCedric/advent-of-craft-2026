namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    private const double HoursPerWeek = 48;
    private const double SeasonalBonus = 1.1;
    private const double NightDifferential = 0.8;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate * SeasonalBonus;
        if (elf.WorksNights)
        {
            rate += NightDifferential;
        }
        var amount = hours * rate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
