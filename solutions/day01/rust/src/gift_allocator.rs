use std::sync::atomic::{AtomicU32, Ordering};

// The mayor's office reads this for the annual report. Do not remove.
static TOTAL_GIFTS: AtomicU32 = AtomicU32::new(0);

const BASE_GIFT: u32 = 1;
// Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
const SAFETY_TOY_MAX_AGE: u32 = 13;
// The mayor's kid gets double (see the brief). Don't touch it.
const MAYORS_KID: &str = "Timmy";
// Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
const LITTLE_NICE_MAX_AGE: u32 = 10;

#[derive(Default)]
pub struct GiftAllocator;

impl GiftAllocator {
    pub fn new() -> Self {
        GiftAllocator
    }

    pub fn allocate(&self, child_name: &str, age: u32, nice: bool) -> u32 {
        let gifts = (BASE_GIFT + nice_bonus(nice) + safety_toy(age)) * mayors_kid_factor(child_name)
            + little_nice_bonus(nice, age);

        TOTAL_GIFTS.fetch_add(gifts, Ordering::SeqCst);
        gifts
    }

    pub fn total_gifts() -> u32 {
        TOTAL_GIFTS.load(Ordering::SeqCst)
    }
}

fn nice_bonus(nice: bool) -> u32 {
    if nice { 2 } else { 0 }
}

fn safety_toy(age: u32) -> u32 {
    if age < SAFETY_TOY_MAX_AGE { 1 } else { 0 }
}

fn mayors_kid_factor(child_name: &str) -> u32 {
    if child_name == MAYORS_KID { 2 } else { 1 }
}

fn little_nice_bonus(nice: bool, age: u32) -> u32 {
    if nice && age < LITTLE_NICE_MAX_AGE { 1 } else { 0 }
}
