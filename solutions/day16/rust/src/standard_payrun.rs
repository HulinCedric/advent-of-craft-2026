use crate::elf::Elf;
use crate::pay::Pay;
use crate::payout::Payout;
use crate::payrun::Payrun;
use crate::week::Week;
use crate::{christmas_supplement, regular_run};

const HOURS_PER_WEEK: f64 = 40.0;

/// Regular weekly run.
#[derive(Default)]
pub struct StandardPayrun;

impl Payrun for StandardPayrun {
    fn payout_for(&self, elf: &Elf, week: &Week) -> Payout {
        regular_run::payout_for(elf, week, regular_pay)
    }
}

fn regular_pay(elf: &Elf, week: &Week) -> Pay {
    let hours = elf.logged_hours.min(HOURS_PER_WEEK);
    let amount = hours * elf.base_rate + christmas_supplement::for_hours(hours, week);
    Pay::new(&elf.id, *week, amount, "REG")
}
