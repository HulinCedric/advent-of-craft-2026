namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun : IPayrun
{
    private readonly PayCalculator _calculator = new();

    public Pay Run(Elf elf, Week week) => _calculator.ComputePay(elf, week, false, true, false);
}
