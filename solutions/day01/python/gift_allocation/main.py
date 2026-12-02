"""Delivery log.

This is the only "test" the old system ever had. It prints what the
allocator did for a few kids and the running total. That's it.

It has never caught a regression. It has never been updated.
"""

from gift_allocation.gift_allocator import GiftAllocator

if __name__ == "__main__":
    a = GiftAllocator()
    print("ALLOC|Carol|20|0|" + str(a.allocate("Carol", 20, False)))
    print("ALLOC|Alice|20|1|" + str(a.allocate("Alice", 20, True)))
    print("ALLOC|Bob|20|0|" + str(a.allocate("Bob", 20, False)))
    print("TOTAL|" + str(GiftAllocator.total_gifts()))
