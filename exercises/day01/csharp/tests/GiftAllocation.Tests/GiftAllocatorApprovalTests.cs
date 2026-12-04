namespace ChristmasTown.Gifts.Tests;

public class GiftAllocatorApprovalTests
{
    [Fact]
    public async Task AllocationMatchesApprovedBaseline()
    {
        var allocator = new GiftAllocator();

        await Combination()
            .Verify(
                (childName, age, nice)
                    => $"{allocator.Allocate(childName, age, nice)} | Total: {GiftAllocator.TotalGifts}",
                ["Carol", "Alice", "Bob", "Timmy"],
                [9, 10, 11, 12, 13, 14, 20],
                [false, true]);
    }
}