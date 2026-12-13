namespace ChristmasTown.Payroll;

internal interface IPayRules
{
    Pay PayFor(Elf elf, Week week);
}
