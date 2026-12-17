namespace ChristmasTown.Payroll;

public class PayTests
{
    private static readonly Week AnyWeek = new(new DateOnly(2026, 12, 7));

    [Theory]
    [InlineData(0.125, 0.13)]
    [InlineData(0.124, 0.12)]
    [InlineData(456.0, 456.0)]
    public void APayIsRoundedHalfUpToTheCent(double amount, double rounded)
    {
        var pay = new Pay("e11", AnyWeek, amount, "REG");

        Assert.Equal(rounded, pay.Amount);
    }
}
