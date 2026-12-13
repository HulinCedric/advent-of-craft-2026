namespace ChristmasTown.Payroll;

public abstract class RegularPayrun : Payrun
{
    protected sealed override void CheckPrerequisites(Elf elf)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);
    }

    protected sealed override string Label => Pay.Regular;
}
