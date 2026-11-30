namespace ChristmasTown.Gifts.Tests;

public class GiftAllocatorCharacterizationTests
{
    [Fact]
    public Task Allocates_gifts_for_every_child_profile()
    {
        var allocator = new GiftAllocator();

        return Combination()
            .Verify(
                (string childName, int age, bool nice) => new
                {
                    Gifts = allocator.Allocate(childName, age, nice),
                    Total = GiftAllocator.TotalGifts
                },
                ["Carol", "Timmy"],
                [0, 9, 10, 11, 12, 13, 14, 20],
                [true, false]);
    }
}
