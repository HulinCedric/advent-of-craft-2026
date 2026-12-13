namespace ChristmasTown.Payroll.Rules;

internal sealed class OnCallOnChristmasEve(IPayRules rules) : IPayRules
{
    private readonly IPayRules _onCallRules = new OnCallRules();

    public Pay PayFor(Elf elf, Week week)
    {
        if (elf.OnCall && week.HasChristmasEve())
        {
            return _onCallRules.PayFor(elf, week);
        }

        return rules.PayFor(elf, week);
    }

    private sealed class OnCallRules : PayRules
    {
        private const double DayOnCall = 2.0;
        private const double NightOnCall = 3.0;

        protected override void CheckPrerequisites(Elf elf)
        {
            Refuse.WithoutAValidContract(elf);
            Refuse.WithoutEnoughRest(elf);
        }

        protected override WorkCalendar Calendar => WorkCalendar.Workshop();

        protected override double Rate(Elf elf) => elf.BaseRate * (elf.WorksNights ? NightOnCall : DayOnCall);

        protected override string Label => Pay.OnCall;
    }
}
