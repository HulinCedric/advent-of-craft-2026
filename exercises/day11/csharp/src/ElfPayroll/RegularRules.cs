namespace ChristmasTown.Payroll;

internal abstract class RegularRules : PayRules
{
    protected sealed override void CheckPrerequisites(Elf elf)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);
    }

    protected sealed override string Label => Pay.Regular;
}
