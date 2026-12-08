use std::io::Write;

use crate::gift::Gift;

pub const LIMIT_PER_REINDEER_KG: f64 = 100.0;

pub fn total_weight(gifts: &[Gift]) -> f64 {
    gifts.iter().map(|g| g.kg).sum()
}

pub fn is_overloaded(total_kg: f64, reindeer_count: u32) -> bool {
    total_kg > LIMIT_PER_REINDEER_KG * f64::from(reindeer_count)
}

pub fn print_load(gifts: &[Gift], reindeer_count: u32, out: &mut impl Write) {
    for g in gifts {
        writeln!(out, "{} {:?}kg", g.name, g.kg).unwrap();
    }

    let total = total_weight(gifts);

    let verdict = if is_overloaded(total, reindeer_count) {
        "OVERLOAD".to_string()
    } else {
        format!("OK {:?}", total)
    };

    writeln!(out, "{}", verdict).unwrap();
}
