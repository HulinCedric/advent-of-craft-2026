namespace ChristmasTown.Payroll.Rules;

internal interface IPayRules
{
    Pay PayFor(Elf elf, Week week);
}
