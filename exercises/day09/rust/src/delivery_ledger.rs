use std::collections::BTreeMap;

use crate::gift::Gift;

pub struct DeliveryLedger {
    night: String,
    lines: Vec<String>,
}

impl DeliveryLedger {
    pub fn new(year: i32, month: u32, day: u32) -> DeliveryLedger {
        DeliveryLedger {
            night: format!("{:04}-{:02}-{:02}", year, month, day),
            lines: Vec::new(),
        }
    }

    pub fn record(&mut self, gift: &Gift, code: Option<String>) {
        if code.is_none() {
            return;
        }
        self.lines.push(self.night.clone() + ";" + &gift.get_id() + ";" + &code.unwrap());
    }

    pub fn lines(&self) -> Vec<String> {
        self.lines.clone()
    }

    pub fn find_last_code(&self, gift_id: &str) -> Option<String> {
        let mut last = None;
        for line in &self.lines {
            let parts: Vec<&str> = line.split(';').collect();
            if parts[1] == gift_id {
                last = Some(parts[2].to_string());
            }
        }
        last
    }

    pub fn count_by_code(&self) -> BTreeMap<String, usize> {
        let mut counts = BTreeMap::new();
        for line in &self.lines {
            let code = line.split(';').collect::<Vec<&str>>()[2].to_string();
            if counts.contains_key(&code) {
                let count = counts[&code];
                counts.insert(code, count + 1);
            } else {
                counts.insert(code, 1);
            }
        }
        counts
    }
}
