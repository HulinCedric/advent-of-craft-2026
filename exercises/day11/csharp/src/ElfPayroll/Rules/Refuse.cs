namespace ChristmasTown.Payroll.Rules;

internal static class Refuse
{
    private const double WeeklyCap = 48;
    private const double MinimumRest = 11;

    internal static void WithoutAValidContract(Elf elf)
    {
        if (elf.BaseRate <= 0)
        {
            throw new ArgumentException("No valid contract for " + elf.Id);
        }
    }

    internal static void AboveTheWeeklyCap(Elf elf)
    {
        if (elf.LoggedHours > WeeklyCap)
        {
            throw new InvalidOperationException("Timesheet above weekly cap for " + elf.Id);
        }
    }

    internal static void WithoutEnoughRest(Elf elf)
    {
        if (elf.RestHours < MinimumRest)
        {
            throw new InvalidOperationException("Not enough rest for " + elf.Id);
        }
    }
}
