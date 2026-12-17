use crate::elf::Elf;
use crate::payout::Payout;
use crate::week::Week;

pub trait Payrun {
    fn payout_for(&self, elf: &Elf, week: &Week) -> Payout;
}
