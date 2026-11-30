using FluentAssertions;
using static ChristmasTown.Gifts.Tests.Setup.ChildBuilder;

namespace ChristmasTown.Gifts.Tests;

public class GiftAllocatorShould
{
    [Fact]
    public void Give_a_single_gift_to_an_older_child_off_the_nice_list() =>
        TheGiftsFor(AnOlderChild()).Should().Be(1);

    private static int TheGiftsFor(Child child) =>
        new GiftAllocator(new AnnualReport()).Allocate(child.Name, child.Age, child.IsOnNiceList);
}
