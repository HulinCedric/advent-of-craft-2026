namespace ChristmasTown.Payroll;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        PayCalculator.CheckContract(elf);
        var hours = WorkCalendar.Workshop().HoursWorked(elf);
        var rate = elf.BaseRate * (elf.WorksNights ? 2.0 : 1.5);
        return new Pay(elf.Id, week, PayCalculator.Round(hours * rate), "OT");
    }
}
