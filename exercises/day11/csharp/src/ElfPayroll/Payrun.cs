namespace ChristmasTown.Payroll;

public abstract class Payrun(IPayrun normalRun) : IPayrun
{
    public Pay Run(Elf elf, Week week) => normalRun.Run(elf, week);
}
