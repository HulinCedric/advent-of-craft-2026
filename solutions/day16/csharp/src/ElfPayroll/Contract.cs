namespace ChristmasTown.Payroll;

internal static class Contract
{
    public static Payout? RefusalFor(Elf elf) =>
        elf.BaseRate <= 0 ? new Payout.Refused("No valid contract for " + elf.Id) : null;
}
