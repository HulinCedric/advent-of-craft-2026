use crate::elf::Elf;
use crate::payout::Payout;

pub fn refusal_for(elf: &Elf) -> Option<Payout> {
    (elf.base_rate <= 0.0).then(|| Payout::Refused(format!("No valid contract for {}", elf.id)))
}
