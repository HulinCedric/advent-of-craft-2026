namespace ChristmasTown.Payroll;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    private readonly PayCalculator _calculator = new();

    public Pay Run(Elf elf, Week week) => _calculator.ComputePay(elf, week, true, elf.WorksNights, false);
}
