#![allow(dead_code)]

use chrono::{NaiveDate, NaiveDateTime, TimeDelta};
use sleigh_team::clock::Clock;
use sleigh_team::model::{Flight, Reindeer};

pub struct FixedClock(pub NaiveDateTime);

impl Clock for FixedClock {
    fn now(&self) -> NaiveDateTime {
        self.0
    }
}

pub fn now() -> NaiveDateTime {
    NaiveDate::from_ymd_opt(2026, 12, 13).unwrap().and_hms_opt(18, 0, 0).unwrap()
}

pub fn hours_ago(hours: i64, plus_minutes: i64) -> NaiveDateTime {
    now() - TimeDelta::hours(hours) + TimeDelta::minutes(plus_minutes)
}

pub fn flight(start: NaiveDateTime, end: NaiveDateTime) -> Flight {
    Flight { start, end }
}

pub fn reindeer(name: &str, healthy: bool, flights: Vec<Flight>) -> Reindeer {
    Reindeer { name: name.to_string(), healthy, flights }
}

pub fn healthy_stable(size: usize) -> Vec<Reindeer> {
    (1..=size).map(|i| reindeer(&format!("Reindeer {i}"), true, vec![])).collect()
}
