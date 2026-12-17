namespace ChristmasTown.Payroll;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    private const double DayMultiplier = 1.5;
    private const double NightMultiplier = 2.0;

    public Payout PayoutFor(Elf elf, Week week) =>
        EveryRun.PayoutFor(elf, week)
        ?? new Payout.Paid(OvertimePay(elf, week));

    private static Pay OvertimePay(Elf elf, Week week)
    {
        var rate = elf.BaseRate * (elf.WorksNights ? NightMultiplier : DayMultiplier);
        return new Pay(elf.Id, week, elf.LoggedHours * rate, "OT");
    }
}
