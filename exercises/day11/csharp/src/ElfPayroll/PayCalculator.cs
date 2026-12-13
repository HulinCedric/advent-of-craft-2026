namespace ChristmasTown.Payroll;

public class PayCalculator
{
    private const double WeeklyCap = 48;

    internal static void CheckContract(Elf e)
    {
        if (e.BaseRate <= 0)
        {
            throw new ArgumentException("No valid contract for " + e.Id);
        }
    }

    internal static void CheckWeeklyCap(Elf e)
    {
        if (e.LoggedHours > WeeklyCap)
        {
            throw new InvalidOperationException("Timesheet above weekly cap for " + e.Id);
        }
    }

    internal static double Round(double amount) => Math.Floor(amount * 100.0 + 0.5) / 100.0;
}
