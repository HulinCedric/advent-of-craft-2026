use chrono::{NaiveDateTime, TimeDelta};

#[derive(Debug, Clone, PartialEq)]
pub struct Flight {
    pub start: NaiveDateTime,
    pub end: NaiveDateTime,
}

impl Flight {
    pub fn time_within(&self, from: NaiveDateTime, to: NaiveDateTime) -> TimeDelta {
        let overlap_start = self.start.max(from);
        let overlap_end = self.end.min(to);
        if overlap_end > overlap_start { overlap_end - overlap_start } else { TimeDelta::zero() }
    }
}

#[derive(Debug, Clone, PartialEq)]
pub struct Reindeer {
    pub name: String,
    pub healthy: bool,
    pub flights: Vec<Flight>,
}
