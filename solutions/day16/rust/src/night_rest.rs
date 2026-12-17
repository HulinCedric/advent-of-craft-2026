use crate::elf::Elf;
use crate::payout::Payout;
use crate::week::Week;

const MINIMUM_REST_HOURS: f64 = 8.0;

pub fn refusal_for(elf: &Elf, week: &Week) -> Option<Payout> {
    (week.has_christmas_eve() && elf.works_nights && elf.rest_hours < MINIMUM_REST_HOURS)
        .then(|| Payout::Refused(format!("Not enough night rest for {}", elf.id)))
}
