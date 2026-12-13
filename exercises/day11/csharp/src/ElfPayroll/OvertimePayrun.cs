namespace ChristmasTown.Payroll;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    private const double DayOvertime = 1.5;
    private const double NightOvertime = 2.0;

    public Pay Run(Elf elf, Week week)
    {
        Refuse.WithoutAValidContract(elf);
        var hours = WorkCalendar.Workshop().HoursWorked(elf);
        var rate = elf.BaseRate * (elf.WorksNights ? NightOvertime : DayOvertime);
        return Pay.For(elf, week, hours, rate, Pay.Overtime);
    }
}
