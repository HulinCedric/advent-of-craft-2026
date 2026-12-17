namespace ChristmasTown.Payroll;

public abstract record Payout
{
    private Payout() { }

    public sealed record Paid(Pay Pay) : Payout;

    public sealed record Refused(string Reason) : Payout;
}
