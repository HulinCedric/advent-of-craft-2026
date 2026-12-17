use crate::elf::Elf;
use crate::pay::Pay;
use crate::payout::Payout;
use crate::week::Week;
use crate::{every_run, night_rest, weekly_cap};

pub fn payout_for(elf: &Elf, week: &Week, regular_pay: fn(&Elf, &Week) -> Pay) -> Payout {
    every_run::payout_for(elf, week)
        .or_else(|| night_rest::refusal_for(elf, week))
        .or_else(|| weekly_cap::refusal_for(elf))
        .unwrap_or_else(|| Payout::Paid(regular_pay(elf, week)))
}
