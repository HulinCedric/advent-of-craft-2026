namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run.</summary>
public class StandardPayrun : IPayrun
{
    private const double HoursPerWeek = 40;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var amount = hours * elf.BaseRate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
