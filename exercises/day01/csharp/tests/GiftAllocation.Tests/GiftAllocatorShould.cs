using ChristmasTown.Gifts.Tests.Setup;
using FluentAssertions;
using static ChristmasTown.Gifts.Tests.Setup.ChildBuilder;

namespace ChristmasTown.Gifts.Tests;

public class GiftAllocatorShould
{
    [Fact]
    public void Give_a_single_gift_to_an_older_child_off_the_nice_list() =>
        TheGiftsFor(AnOlderChild()).Should().Be(1);

    [Fact]
    public void Give_two_more_gifts_to_a_child_on_the_nice_list() =>
        TheGiftsFor(AnOlderChild().OnTheNiceList()).Should().Be(3);

    [Fact]
    public void Give_a_safety_toy_to_a_young_child() =>
        TheGiftsFor(AYoungChild()).Should().Be(2);

    [Fact]
    public void Give_the_mayors_kid_double() =>
        TheGiftsFor(AnOlderChild().WhoIsTheMayorsKid()).Should().Be(2);

    [Fact]
    public void Double_the_nice_list_gifts_of_the_mayors_kid() =>
        TheGiftsFor(AnOlderChild().OnTheNiceList().WhoIsTheMayorsKid()).Should().Be(6);

    [Fact]
    public void Double_the_safety_toy_of_the_mayors_kid() =>
        TheGiftsFor(AYoungChild().WhoIsTheMayorsKid()).Should().Be(4);

    [Fact]
    public void Give_a_holiday_season_bonus_to_a_little_child_on_the_nice_list() =>
        TheGiftsFor(ALittleChild().OnTheNiceList()).Should().Be(5);

    [Fact]
    public void Give_no_holiday_season_bonus_to_a_little_child_off_the_nice_list() =>
        TheGiftsFor(ALittleChild()).Should().Be(2);

    [Fact]
    public void Give_no_holiday_season_bonus_to_a_young_child_on_the_nice_list() =>
        TheGiftsFor(TheYoungestYoungChild().OnTheNiceList()).Should().Be(4);

    [Fact]
    public void Give_the_mayors_kid_his_holiday_season_bonus_after_doubling_his_gifts() =>
        TheGiftsFor(ALittleChild().OnTheNiceList().WhoIsTheMayorsKid()).Should().Be(9);

    [Fact]
    public void Record_every_allocation_in_the_annual_report()
    {
        var annualReport = new AnnualReport();
        var allocator = new GiftAllocator(annualReport);

        allocator.AllocateGiftsTo(AnOlderChild());
        allocator.AllocateGiftsTo(AnOlderChild().OnTheNiceList().WhoIsTheMayorsKid());

        annualReport.TotalGifts.Should().Be(7);
    }

    [Fact]
    public void Record_every_allocation_in_the_mayors_annual_report_by_default()
    {
        new GiftAllocator().AllocateGiftsTo(AnOlderChild().OnTheNiceList());

        GiftAllocator.TotalGifts.Should().Be(3);
    }

    private static int TheGiftsFor(Child child) =>
        new GiftAllocator(new AnnualReport()).AllocateGiftsTo(child);
}
