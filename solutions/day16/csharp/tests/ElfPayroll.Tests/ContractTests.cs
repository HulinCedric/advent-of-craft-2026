namespace ChristmasTown.Payroll;

public class ContractTests
{
    private static readonly Week AnyWeek = new(new DateOnly(2026, 12, 7));

    public static TheoryData<IPayrun> EveryRun =>
        [new StandardPayrun(), new NightShiftPayrun(), new PeakSeasonPayrun(), new OvertimePayrun()];

    [Theory]
    [MemberData(nameof(EveryRun))]
    public void EveryRunRefusesAnElfWithoutAValidContract(IPayrun payrun)
    {
        var noContract = new Elf("e11", "Cocoa", 0, 38, 14, false, false);

        var payout = payrun.PayoutFor(noContract, AnyWeek);

        var refused = Assert.IsType<Payout.Refused>(payout);
        Assert.Equal("No valid contract for e11", refused.Reason);
    }
}
