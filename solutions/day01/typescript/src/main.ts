import { GiftAllocator } from "./giftAllocator.ts";

/**
 * Delivery log.
 *
 * This is the only "test" the old system ever had. It prints what the
 * allocator did for a few kids and the running total. That's it.
 *
 * It has never caught a regression. It has never been updated.
 */
const a = new GiftAllocator();
console.log("ALLOC|Carol|20|0|" + a.allocate("Carol", 20, false));
console.log("ALLOC|Alice|20|1|" + a.allocate("Alice", 20, true));
console.log("ALLOC|Bob|20|0|" + a.allocate("Bob", 20, false));
console.log("TOTAL|" + GiftAllocator.totalGifts);
