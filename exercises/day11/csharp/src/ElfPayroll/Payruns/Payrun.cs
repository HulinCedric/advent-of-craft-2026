using ChristmasTown.Payroll.Rules;

namespace ChristmasTown.Payroll.Payruns;

public abstract class Payrun : IPayrun
{
    private readonly IPayRules _rules;

    private protected Payrun(IPayRules rules)
    {
        _rules = new OnCallOnChristmasEve(rules);
    }

    public Pay Run(Elf elf, Week week) => _rules.PayFor(elf, week);
}
