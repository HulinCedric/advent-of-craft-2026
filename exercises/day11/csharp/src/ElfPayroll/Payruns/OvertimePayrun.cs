using ChristmasTown.Payroll.Rules;

namespace ChristmasTown.Payroll.Payruns;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun() : Payrun(new OvertimeRules())
{
    private sealed class OvertimeRules : PayRules
    {
        private const double DayOvertime = 1.5;
        private const double NightOvertime = 2.0;

        protected override void CheckPrerequisites(Elf elf)
        {
            Refuse.WithoutAValidContract(elf);
        }

        protected override WorkCalendar Calendar => WorkCalendar.Workshop();

        protected override double Rate(Elf elf) => elf.BaseRate * (elf.WorksNights ? NightOvertime : DayOvertime);

        protected override string Label => Pay.Overtime;
    }
}
