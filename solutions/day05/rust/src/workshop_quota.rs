use std::collections::BTreeMap;

use crate::adjustment::Adjustment;

const QUOTA: i32 = 50;

pub fn workshops_under_quota(adjustments: &[Adjustment]) -> Vec<String> {
    let mut totals: BTreeMap<&str, i32> = BTreeMap::new();
    for a in adjustments {
        *totals.entry(a.workshop.as_str()).or_insert(0) += a.units;
    }
    totals
        .into_iter()
        .filter(|(_, total)| *total < QUOTA)
        .map(|(workshop, _)| workshop.to_string())
        .collect()
}
