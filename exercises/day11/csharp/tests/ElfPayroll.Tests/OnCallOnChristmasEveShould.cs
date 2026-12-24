using ChristmasTown.Payroll.Payruns;
using ChristmasTown.Payroll.Setup;
using FluentAssertions;
using static ChristmasTown.Payroll.Roster;
using static ChristmasTown.Payroll.Setup.ElfBuilder;
using static ChristmasTown.Payroll.Setup.Shift;

namespace ChristmasTown.Payroll;

public class OnCallOnChristmasEveShould
{
    private readonly IPayrun _peakSeasonRun = new PeakSeasonPayrun();

    public static TheoryData<IPayrun> EveryRun =>
        new() { new StandardPayrun(), new NightShiftPayrun(), new PeakSeasonPayrun(), new OvertimePayrun() };

    [Theory]
    [MemberData(nameof(EveryRun), DisableDiscoveryEnumeration = true)]
    public void BePaidOnCallByEveryRun(IPayrun run) =>
        run.Run(AnElf().OnCall().WithTimesheetOf(52), ChristmasWeek)
            .Should().Be(new Pay("e01", ChristmasWeek, 1248.00, "ON-CALL"));

    [Theory]
    [InlineData(Day, 52, 1248.00, "every hour at double the base rate, no weekly cap")]
    [InlineData(Night, 50, 1800.00, "every hour at triple the base rate, no night differential")]
    [InlineData(Day, 38, 912.00, "no seasonal bonus")]
    public void BePaidTheOnCallWay(Shift shift, double timesheet, double pay, string rule) =>
        _peakSeasonRun.Run(AnElf().OnCall().On(shift).WithTimesheetOf(timesheet), ChristmasWeek)
            .Amount.Should().Be(pay, rule);

    [Fact]
    public void BeRefusedWithLessThan11HoursOfRest() =>
        _peakSeasonRun.Invoking(run => run.Run(AnElf().OnCall().WithRestOf(10), ChristmasWeek))
            .Should().Throw<InvalidOperationException>();

    [Fact]
    public void BePaidWithExactly11HoursOfRest() =>
        _peakSeasonRun.Run(AnElf().OnCall().WithRestOf(11), ChristmasWeek)
            .Should().Be(new Pay("e01", ChristmasWeek, 912.00, "ON-CALL"));

    [Fact]
    public void BeRefusedWithoutAValidContract() =>
        _peakSeasonRun.Invoking(run => run.Run(AnElf().OnCall().AtBaseRate(0), ChristmasWeek))
            .Should().Throw<ArgumentException>();

    [Fact]
    public void BeRefusedForTheContractBeforeTheRest() =>
        _peakSeasonRun.Invoking(run => run.Run(AnElf().OnCall().AtBaseRate(0).WithRestOf(10), ChristmasWeek))
            .Should().Throw<ArgumentException>();

    [Fact]
    public void LeaveAnElfNotOnCallPaidAsBefore() =>
        _peakSeasonRun.Run(AnElf(), ChristmasWeek)
            .Should().Be(new Pay("e01", ChristmasWeek, 501.60, "REG"));

    [Fact]
    public void LeaveAnOnCallElfPaidAsBeforeOutsideChristmasWeek() =>
        _peakSeasonRun.Run(AnElf().OnCall(), PeakWeek)
            .Should().Be(new Pay("e01", PeakWeek, 501.60, "REG"));
}
