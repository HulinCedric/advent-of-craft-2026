use crate::elf::Elf;
use crate::payout::Payout;
use crate::week::Week;
use crate::{contract, on_call_pay};

pub fn payout_for(elf: &Elf, week: &Week) -> Option<Payout> {
    contract::refusal_for(elf).or_else(|| on_call_pay::payout_for(elf, week))
}
