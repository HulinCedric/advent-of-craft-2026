use leak_alerts::{Alert, Elf, LeakAlerts, Reading};
use std::io;
use std::time::{Duration, SystemTime};

fn elf(name: &str, shift: i32) -> Elf {
    Elf {
        name: name.into(),
        shift,
    }
}

fn reading(zone: &str, level: i32) -> Reading {
    Reading {
        zone: zone.into(),
        level,
    }
}

fn run(
    readings: Vec<Reading>,
    elves: &[Elf],
    pager: impl FnMut(&str, &Alert) -> io::Result<()>,
) -> Vec<Alert> {
    LeakAlerts::new(|| Ok(readings.clone()), pager).alerts_for("north", elves)
}

#[test]
fn alerts_the_night_elf_when_the_level_is_low() {
    let alerts = run(vec![reading("north", 8)], &[elf("Pip", 3)], |_, _| Ok(()));
    assert_eq!(alerts.len(), 1);
    assert_eq!((&*alerts[0].elf, alerts[0].level), ("Pip", 8));
}

#[test]
fn stays_quiet_when_the_level_is_fine() {
    assert!(run(vec![reading("north", 20)], &[elf("Pip", 3)], |_, _| Ok(())).is_empty());
}

#[test]
fn does_not_page_the_day_shift() {
    assert!(run(vec![reading("north", 8)], &[elf("Tilly", 1)], |_, _| Ok(())).is_empty());
}

#[test]
fn ignores_readings_from_other_zones() {
    assert!(run(vec![reading("south", 8)], &[elf("Pip", 4)], |_, _| Ok(())).is_empty());
}

#[test]
fn every_alert_is_paged() {
    let mut paged = Vec::new();
    let alerts = run(vec![reading("north", 5)], &[elf("Pip", 3)], |_, alert| {
        paged.push(alert.clone());
        Ok(())
    });
    assert_eq!(alerts, paged);
}

#[test]
fn counts_elves_on_shifts_three_and_four() {
    let service = LeakAlerts::new(|| Ok(vec![]), |_, _| Ok(()));
    assert_eq!(
        service.night_coverage(&[elf("Pip", 3), elf("Wren", 4), elf("Tilly", 1)]),
        2
    );
}

#[test]
fn stamps_the_alert_with_the_current_time() {
    let alerts = run(vec![reading("north", 5)], &[elf("Pip", 3)], |_, _| Ok(()));
    let delta = SystemTime::now()
        .duration_since(alerts[0].at)
        .unwrap_or_else(|e| e.duration());
    assert!(delta <= Duration::from_millis(350));
}
