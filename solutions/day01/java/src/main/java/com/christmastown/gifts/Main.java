package com.christmastown.gifts;

/**
 * Delivery log.
 *
 * This is the only "test" the old system ever had. It prints what the
 * allocator did for a few kids and the running total. That's it.
 *
 * It has never caught a regression. It has never been updated.
 */
public class Main {
    public static void main(String[] args) {
        GiftAllocator a = new GiftAllocator();
        System.out.println("ALLOC|Carol|20|0|" + a.allocate("Carol", 20, false));
        System.out.println("ALLOC|Alice|20|1|" + a.allocate("Alice", 20, true));
        System.out.println("ALLOC|Bob|20|0|" + a.allocate("Bob", 20, false));
        System.out.println("TOTAL|" + GiftAllocator.getTotalGifts());
    }
}
