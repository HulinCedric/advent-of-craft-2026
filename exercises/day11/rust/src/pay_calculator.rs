use crate::elf::Elf;
use crate::pay::Pay;
use crate::week::Week;
use crate::work_calendar::WorkCalendar;

const WEEKLY_CAP: f64 = 48.0;

#[derive(Default)]
pub struct PayCalculator;

impl PayCalculator {
    pub fn compute_pay(
        &self,
        e: &Elf,
        w: &Week,
        overtime: bool,
        night_shift: bool,
        seasonal: bool,
    ) -> Result<Pay, String> {
        self.check_contract(e)?;
        if !overtime {
            self.check_weekly_cap(e)?;
        }
        let cal = if overtime {
            WorkCalendar::workshop()
        } else if seasonal {
            WorkCalendar::peak()
        } else {
            WorkCalendar::standard()
        };
        let hours = cal.hours_worked(e);
        let mut rate = e.base_rate;
        if overtime {
            rate *= if night_shift { 2.0 } else { 1.5 };
        }
        if seasonal && !overtime {
            rate *= 1.1;
        }
        if night_shift && !overtime {
            rate += 0.8;
        }
        Ok(Pay {
            elf_id: e.id.clone(),
            week: *w,
            amount: self.round(hours * rate),
            kind: if overtime { "OT" } else { "REG" },
        })
    }

    fn check_contract(&self, e: &Elf) -> Result<(), String> {
        if e.base_rate <= 0.0 {
            return Err(format!("No valid contract for {}", e.id));
        }
        Ok(())
    }

    fn check_weekly_cap(&self, e: &Elf) -> Result<(), String> {
        if e.logged_hours > WEEKLY_CAP {
            return Err(format!("Timesheet above weekly cap for {}", e.id));
        }
        Ok(())
    }

    fn round(&self, amount: f64) -> f64 {
        (amount * 100.0).round() / 100.0
    }
}
