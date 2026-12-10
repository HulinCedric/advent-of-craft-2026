use crate::elf::Elf;
use crate::pay::Pay;
use crate::pay_calculator::PayCalculator;
use crate::payrun::Payrun;
use crate::week::Week;

/// Weekly run for the elves working nights, outside the peak season.
#[derive(Default)]
pub struct NightShiftPayrun {
    calculator: PayCalculator,
}

impl Payrun for NightShiftPayrun {
    fn pay(&self, elf: &Elf, week: &Week) -> Result<Pay, String> {
        self.calculator.compute_pay(elf, week, false, true, false)
    }
}
