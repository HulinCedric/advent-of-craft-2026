//! Approval test: the allocator's behavior must match the approved baseline
//! (snapshots/gift_allocator_approval__allocation_matches_approved_baseline.snap, next to this file).
//!
//! The baseline was captured from the LEGACY code before the refactor. If this
//! test fails, you changed behavior, even if the change "looks like a fix."

use gift_allocation::GiftAllocator;

fn line(allocator: &GiftAllocator, name: &str, age: u32, nice: bool) -> String {
    format!("{name},{age},{nice} -> {}\n", allocator.allocate(name, age, nice))
}

#[test]
fn allocation_matches_approved_baseline() {
    let allocator = GiftAllocator::new();
    let mut report = String::new();

    report += &line(&allocator, "Carol", 20, false); // base: naughty adult
    report += &line(&allocator, "Alice", 20, true); // nice: +2
    report += &line(&allocator, "Carol", 12, false); // under 13: +1
    report += &line(&allocator, "Carol", 13, false); // 13: no bonus (the comment says 18)
    report += &line(&allocator, "Timmy", 20, false); // Timmy: doubled
    report += &line(&allocator, "Timmy", 8, true); // doubled BEFORE the little-nice bonus
    report += &line(&allocator, "Emma", 8, true); // nice and under 10: +1
    report += &line(&allocator, "Emma", 12, true); // ...and nice at 12
    report += &format!("TOTAL|{}\n", GiftAllocator::total_gifts());

    insta::assert_snapshot!(report);
}
