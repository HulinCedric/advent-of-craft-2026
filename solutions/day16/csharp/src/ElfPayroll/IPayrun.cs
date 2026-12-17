namespace ChristmasTown.Payroll;

public interface IPayrun
{
    Payout PayoutFor(Elf elf, Week week);
}
