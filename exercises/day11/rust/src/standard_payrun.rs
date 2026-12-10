use crate::elf::Elf;
use crate::pay::Pay;
use crate::pay_calculator::PayCalculator;
use crate::payrun::Payrun;
use crate::week::Week;

/// Regular weekly run for the day-shift elves.
#[derive(Default)]
pub struct StandardPayrun {
    calculator: PayCalculator,
}

impl Payrun for StandardPayrun {
    fn pay(&self, elf: &Elf, week: &Week) -> Result<Pay, String> {
        self.calculator.compute_pay(elf, week, false, false, false)
    }
}
