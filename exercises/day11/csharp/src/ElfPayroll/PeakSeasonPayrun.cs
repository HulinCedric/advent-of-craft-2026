namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    private readonly PayCalculator _calculator = new();

    public Pay Run(Elf elf, Week week) => _calculator.ComputePay(elf, week, false, elf.WorksNights, true);
}
