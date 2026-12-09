use std::io;
use std::thread;
use std::time::{Duration, SystemTime};

pub struct Elf {
    pub name: String,
    pub shift: i32,
}

impl Elf {
    fn is_on_night_shift(&self) -> bool {
        matches!(self.shift, 3 | 4)
    }
}

#[derive(Clone)]
pub struct Reading {
    pub zone: String,
    pub level: i32,
}

#[derive(Clone, Debug, PartialEq)]
pub struct Alert {
    pub elf: String,
    pub level: i32,
    pub at: SystemTime,
}

const LOW_WATER_LEVEL: i32 = 12;
const PAGER_GAP: Duration = Duration::from_millis(200);

pub struct LeakAlerts<R, P, C> {
    readings: R,
    pager: P,
    key: String,
    clock: C,
}

impl<R, P, C> LeakAlerts<R, P, C>
where
    R: FnMut() -> io::Result<Vec<Reading>>,
    P: FnMut(&str, &Alert) -> io::Result<()>,
    C: Fn() -> SystemTime,
{
    pub fn new(readings: R, pager: P, key: &str, clock: C) -> Self {
        Self {
            readings,
            pager,
            key: key.into(),
            clock,
        }
    }

    pub fn alerts_for(&mut self, zone: &str, elves: &[Elf]) -> io::Result<Vec<Alert>> {
        let lowest = (self.readings)()?
            .into_iter()
            .filter(|r| r.zone == zone && r.level < LOW_WATER_LEVEL)
            .map(|r| r.level)
            .min();
        Ok(match lowest {
            Some(level) => self.page_the_night_shift(elves, level),
            None => Vec::new(),
        })
    }

    fn page_the_night_shift(&mut self, elves: &[Elf], level: i32) -> Vec<Alert> {
        let mut paged = Vec::new();
        for elf in elves.iter().filter(|elf| elf.is_on_night_shift()) {
            let alert = Alert {
                elf: elf.name.clone(),
                level,
                at: (self.clock)(),
            };
            if (self.pager)(&self.key, &alert).is_ok() {
                paged.push(alert);
            }
            thread::sleep(PAGER_GAP);
        }
        paged
    }

    pub fn night_coverage(&self, elves: &[Elf]) -> usize {
        elves.iter().filter(|elf| elf.is_on_night_shift()).count()
    }
}
