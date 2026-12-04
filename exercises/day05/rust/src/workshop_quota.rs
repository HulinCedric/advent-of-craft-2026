use crate::adjustment::Adjustment;

pub fn workshops_under_quota(adjustments: &[Adjustment]) -> Vec<String> {
    let mut under = Vec::new();
    for a in adjustments {
        if a.units < 50 {
            under.push(a.workshop.clone());
        }
    }
    under
}
