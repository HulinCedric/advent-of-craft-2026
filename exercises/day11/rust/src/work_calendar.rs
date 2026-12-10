use crate::elf::Elf;

pub struct WorkCalendar {
    weekly_limit: f64,
}

impl WorkCalendar {
    pub fn standard() -> Self {
        Self { weekly_limit: 40.0 }
    }

    pub fn peak() -> Self {
        Self { weekly_limit: 48.0 }
    }

    pub fn workshop() -> Self {
        Self {
            weekly_limit: f64::MAX,
        }
    }

    pub fn hours_worked(&self, elf: &Elf) -> f64 {
        elf.logged_hours.min(self.weekly_limit)
    }
}
