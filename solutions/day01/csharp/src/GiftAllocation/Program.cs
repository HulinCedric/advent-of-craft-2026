// Delivery log.
//
// This is the only "test" the old system ever had. It prints what the
// allocator did for a few kids and the running total. That's it.
//
// It has never caught a regression. It has never been updated.

using ChristmasTown.Gifts;

var a = new GiftAllocator();
Console.WriteLine("ALLOC|Carol|20|0|" + a.Allocate("Carol", 20, false));
Console.WriteLine("ALLOC|Alice|20|1|" + a.Allocate("Alice", 20, true));
Console.WriteLine("ALLOC|Bob|20|0|" + a.Allocate("Bob", 20, false));
Console.WriteLine("TOTAL|" + GiftAllocator.TotalGifts);
