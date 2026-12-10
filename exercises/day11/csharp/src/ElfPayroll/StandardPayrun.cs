namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun : IPayrun
{
    private readonly PayCalculator _calculator = new();

    public Pay Run(Elf elf, Week week) => _calculator.ComputePay(elf, week, false, false, false);
}
