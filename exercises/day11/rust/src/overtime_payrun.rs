use crate::elf::Elf;
use crate::pay::Pay;
use crate::pay_calculator::PayCalculator;
use crate::payrun::Payrun;
use crate::week::Week;

/// Pays the timesheets that the regular runs refuse because they are above the weekly cap.
#[derive(Default)]
pub struct OvertimePayrun {
    calculator: PayCalculator,
}

impl Payrun for OvertimePayrun {
    fn pay(&self, elf: &Elf, week: &Week) -> Result<Pay, String> {
        self.calculator.compute_pay(elf, week, true, elf.works_nights, false)
    }
}
