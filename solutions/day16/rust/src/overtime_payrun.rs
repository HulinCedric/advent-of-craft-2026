use crate::elf::Elf;
use crate::every_run;
use crate::pay::Pay;
use crate::payout::Payout;
use crate::payrun::Payrun;
use crate::week::Week;

const DAY_MULTIPLIER: f64 = 1.5;
const NIGHT_MULTIPLIER: f64 = 2.0;

/// Pays the timesheets that the regular runs refuse because they are above the weekly cap.
#[derive(Default)]
pub struct OvertimePayrun;

impl Payrun for OvertimePayrun {
    fn payout_for(&self, elf: &Elf, week: &Week) -> Payout {
        every_run::payout_for(elf, week).unwrap_or_else(|| Payout::Paid(overtime_pay(elf, week)))
    }
}

fn overtime_pay(elf: &Elf, week: &Week) -> Pay {
    let rate = elf.base_rate
        * if elf.works_nights {
            NIGHT_MULTIPLIER
        } else {
            DAY_MULTIPLIER
        };
    Pay::new(&elf.id, *week, elf.logged_hours * rate, "OT")
}
