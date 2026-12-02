//! Delivery log.
//!
//! This is the only "test" the old system ever had. It prints what the
//! allocator did for a few kids and the running total. That's it.
//!
//! It has never caught a regression. It has never been updated.

use gift_allocation::GiftAllocator;

fn main() {
    let a = GiftAllocator::new();
    println!("ALLOC|Carol|20|0|{}", a.allocate("Carol", 20, false));
    println!("ALLOC|Alice|20|1|{}", a.allocate("Alice", 20, true));
    println!("ALLOC|Bob|20|0|{}", a.allocate("Bob", 20, false));
    println!("TOTAL|{}", GiftAllocator::total_gifts());
}
