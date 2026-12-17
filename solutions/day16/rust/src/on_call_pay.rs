use crate::elf::Elf;
use crate::pay::Pay;
use crate::payout::Payout;
use crate::week::Week;

const MINIMUM_REST_HOURS: f64 = 11.0;
const DAY_MULTIPLIER: f64 = 2.0;
const NIGHT_MULTIPLIER: f64 = 3.0;

pub fn payout_for(elf: &Elf, week: &Week) -> Option<Payout> {
    if !(elf.on_call && week.has_christmas_eve()) {
        return None;
    }
    if elf.rest_hours < MINIMUM_REST_HOURS {
        return Some(Payout::Refused(format!("Not enough rest for {}", elf.id)));
    }
    Some(Payout::Paid(on_call(elf, week)))
}

fn on_call(elf: &Elf, week: &Week) -> Pay {
    let multiplier = if elf.works_nights {
        NIGHT_MULTIPLIER
    } else {
        DAY_MULTIPLIER
    };
    Pay::new(
        &elf.id,
        *week,
        elf.logged_hours * elf.base_rate * multiplier,
        "ON-CALL",
    )
}
