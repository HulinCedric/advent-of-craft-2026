namespace ChristmasTown.Gifts.Tests.Setup;

public static class GiftAllocatorExtensions
{
    public static int AllocateGiftsTo(this GiftAllocator allocator, Child child) =>
        allocator.Allocate(child.Name, child.Age, child.IsOnNiceList);
}
