namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights.</summary>
public class NightShiftPayrun : IPayrun
{
    private const double HoursPerWeek = 40;
    private const double NightDifferential = 0.8;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate + NightDifferential;
        var amount = hours * rate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
