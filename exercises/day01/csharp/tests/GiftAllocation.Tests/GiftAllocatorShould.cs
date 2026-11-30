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

    private static int TheGiftsFor(Child child) =>
        new GiftAllocator(new AnnualReport()).Allocate(child.Name, child.Age, child.IsOnNiceList);
}
