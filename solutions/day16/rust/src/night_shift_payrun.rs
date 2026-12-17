use crate::elf::Elf;
use crate::pay::Pay;
use crate::payout::Payout;
use crate::payrun::Payrun;
use crate::week::Week;
use crate::{christmas_supplement, regular_run};

const HOURS_PER_WEEK: f64 = 40.0;
const NIGHT_DIFFERENTIAL: f64 = 0.8;

/// Weekly run for the elves working nights.
#[derive(Default)]
pub struct NightShiftPayrun;

impl Payrun for NightShiftPayrun {
    fn payout_for(&self, elf: &Elf, week: &Week) -> Payout {
        regular_run::payout_for(elf, week, regular_pay)
    }
}

fn regular_pay(elf: &Elf, week: &Week) -> Pay {
    let hours = elf.logged_hours.min(HOURS_PER_WEEK);
    let rate = elf.base_rate + NIGHT_DIFFERENTIAL;
    let amount = hours * rate + christmas_supplement::for_hours(hours, week);
    Pay::new(&elf.id, *week, amount, "REG")
}
