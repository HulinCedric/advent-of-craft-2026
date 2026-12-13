namespace ChristmasTown.Payroll;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    private readonly IPayrun _run = new Overtime();

    public Pay Run(Elf elf, Week week) => _run.Run(elf, week);

    private sealed class Overtime : IPayrun
    {
        private const double DayOvertime = 1.5;
        private const double NightOvertime = 2.0;

        public Pay Run(Elf elf, Week week)
        {
            Refuse.WithoutAValidContract(elf);

            return Pay.For(elf, week, WorkCalendar.Workshop().HoursWorked(elf), Rate(elf), Pay.Overtime);
        }

        private static double Rate(Elf elf) => elf.BaseRate * (elf.WorksNights ? NightOvertime : DayOvertime);
    }
}
