using FluentAssertions;

namespace ChristmasTown.Payroll;

public class WeekShould
{
    [Theory]
    [InlineData(17, false, "Christmas Eve is the day after the week ends")]
    [InlineData(18, true, "Christmas Eve is the last day of the week")]
    [InlineData(24, true, "Christmas Eve is the first day of the week")]
    [InlineData(25, false, "the week starts after Christmas Eve")]
    public void TellWhetherItIncludesChristmasEve(int startingDayOfDecember, bool includesChristmasEve, string rule) =>
        new Week(new DateOnly(2026, 12, startingDayOfDecember)).HasChristmasEve()
            .Should().Be(includesChristmasEve, rule);
}
