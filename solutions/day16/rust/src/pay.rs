use crate::week::Week;

#[derive(Debug, Clone, PartialEq)]
pub struct Pay {
    pub elf_id: String,
    pub week: Week,
    pub amount: f64,
    pub kind: &'static str,
}

impl Pay {
    pub fn new(elf_id: &str, week: Week, amount: f64, kind: &'static str) -> Self {
        Self {
            elf_id: elf_id.to_string(),
            week,
            amount: (amount * 100.0).round() / 100.0,
            kind,
        }
    }
}
