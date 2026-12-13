namespace ChristmasTown.Payroll;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun() : Payrun(new OvertimeRules())
{
    private sealed class OvertimeRules : IPayRules
    {
        private const double DayOvertime = 1.5;
        private const double NightOvertime = 2.0;

        public Pay PayFor(Elf elf, Week week)
        {
            CheckPrerequisites(elf);

            return Pay.For(elf, week, Calendar.HoursWorked(elf), Rate(elf), Label);
        }

        private static void CheckPrerequisites(Elf elf)
        {
            Refuse.WithoutAValidContract(elf);
        }

        private static WorkCalendar Calendar => WorkCalendar.Workshop();

        private static double Rate(Elf elf) => elf.BaseRate * (elf.WorksNights ? NightOvertime : DayOvertime);

        private static string Label => Pay.Overtime;
    }
}
