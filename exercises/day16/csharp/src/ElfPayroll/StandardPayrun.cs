namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun : IPayrun
{
    private const double HoursPerWeek = 40;
    private const double DayOnCallMultiplier = 2.0;
    private const double NightOnCallMultiplier = 3.0;

    public Pay Run(Elf elf, Week week)
    {
        Contract.Check(elf);

        if (OnCallPay.CanApplyTo(elf, week))
        {
            var multiplier = elf.WorksNights ? NightOnCallMultiplier : DayOnCallMultiplier;
            var onCallAmount = elf.LoggedHours * elf.BaseRate * multiplier;
            return new Pay(elf.Id, week, Math.Floor(onCallAmount * 100.0 + 0.5) / 100.0, "ON-CALL");
        }

        WeeklyCap.Check(elf);

        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var amount = hours * elf.BaseRate;
        return new Pay(elf.Id, week, Math.Floor(amount * 100.0 + 0.5) / 100.0, "REG");
    }
}
