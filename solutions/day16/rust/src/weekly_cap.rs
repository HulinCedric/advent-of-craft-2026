use crate::elf::Elf;
use crate::payout::Payout;

pub const HOURS: f64 = 48.0;

pub fn refusal_for(elf: &Elf) -> Option<Payout> {
    (elf.logged_hours > HOURS)
        .then(|| Payout::Refused(format!("Timesheet above weekly cap for {}", elf.id)))
}
