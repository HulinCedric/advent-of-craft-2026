namespace ChristmasTown.Payroll;

public class PayCalculator
{
    private const double WeeklyCap = 48;

    public Pay ComputePay(Elf e, Week w, bool overtime, bool nightShift, bool seasonal)
    {
        CheckContract(e);
        if (!overtime)
        {
            CheckWeeklyCap(e);
        }
        var cal = overtime
            ? WorkCalendar.Workshop()
            : (seasonal ? WorkCalendar.Peak() : WorkCalendar.Standard());
        var hours = cal.HoursWorked(e);
        var rate = e.BaseRate;
        if (overtime)
        {
            rate *= nightShift ? 2.0 : 1.5;
        }
        if (seasonal && !overtime)
        {
            rate *= 1.1;
        }
        if (nightShift && !overtime)
        {
            rate += 0.8;
        }
        return new Pay(e.Id, w, Round(hours * rate), overtime ? "OT" : "REG");
    }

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
