use crate::elf::Elf;
use crate::pay::Pay;
use crate::payout::Payout;
use crate::payrun::Payrun;
use crate::week::Week;
use crate::{christmas_supplement, regular_run};

const HOURS_PER_WEEK: f64 = 48.0;
const SEASONAL_BONUS: f64 = 1.1;
const NIGHT_DIFFERENTIAL: f64 = 0.8;

/// Weekly run during the peak season (November and December).
#[derive(Default)]
pub struct PeakSeasonPayrun;

impl Payrun for PeakSeasonPayrun {
    fn payout_for(&self, elf: &Elf, week: &Week) -> Payout {
        regular_run::payout_for(elf, week, regular_pay)
    }
}

fn regular_pay(elf: &Elf, week: &Week) -> Pay {
    let hours = elf.logged_hours.min(HOURS_PER_WEEK);
    let mut rate = elf.base_rate * SEASONAL_BONUS;
    if elf.works_nights {
        rate += NIGHT_DIFFERENTIAL;
    }
    let amount = hours * rate + christmas_supplement::for_hours(hours, week);
    Pay::new(&elf.id, *week, amount, "REG")
}
