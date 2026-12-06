use std::io::Write;

use crate::gift::Gift;

pub fn print_load(gifts: &[Gift], out: &mut impl Write) {
    let mut total = 0.0;
    for g in gifts {
        total += g.kg;
        writeln!(out, "{} {:?}kg", g.name, g.kg).unwrap();
    }
    if total > 500.0 {
        writeln!(out, "OVERLOAD").unwrap();
    } else {
        writeln!(out, "OK {:?}", total).unwrap();
    }
}
