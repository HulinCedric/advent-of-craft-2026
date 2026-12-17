use crate::week::Week;

const PER_PAID_HOUR: f64 = 0.50;
const ON_FIRST_PAID_HOURS: f64 = 20.0;

pub fn for_hours(paid_hours: f64, week: &Week) -> f64 {
    if week.has_christmas_eve() {
        PER_PAID_HOUR * paid_hours.min(ON_FIRST_PAID_HOURS)
    } else {
        0.0
    }
}
