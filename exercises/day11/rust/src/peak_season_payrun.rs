use crate::elf::Elf;
use crate::pay::Pay;
use crate::pay_calculator::PayCalculator;
use crate::payrun::Payrun;
use crate::week::Week;

/// Weekly run during the peak season (November and December).
#[derive(Default)]
pub struct PeakSeasonPayrun {
    calculator: PayCalculator,
}

impl Payrun for PeakSeasonPayrun {
    fn pay(&self, elf: &Elf, week: &Week) -> Result<Pay, String> {
        self.calculator.compute_pay(elf, week, false, elf.works_nights, true)
    }
}
