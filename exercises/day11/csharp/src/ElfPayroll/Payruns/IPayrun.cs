namespace ChristmasTown.Payroll.Payruns;

public interface IPayrun
{
    Pay Run(Elf elf, Week week);
}
