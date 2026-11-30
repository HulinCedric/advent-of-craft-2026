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

    private static int TheGiftsFor(Child child) =>
        new GiftAllocator(new AnnualReport()).Allocate(child.Name, child.Age, child.IsOnNiceList);
}
