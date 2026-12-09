use leak_alerts::{Alert, Elf, LeakAlerts, Reading};
use std::io;
use std::time::{Duration, Instant, SystemTime, UNIX_EPOCH};

fn fixed_time() -> SystemTime {
    UNIX_EPOCH + Duration::from_secs(1_796_091_600)
}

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
    LeakAlerts::new(|| Ok(readings.clone()), pager, "test-key", fixed_time)
        .alerts_for("north", elves)
        .unwrap()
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
    let service = LeakAlerts::new(|| Ok(vec![]), |_, _| Ok(()), "test-key", fixed_time);
    assert_eq!(
        service.night_coverage(&[elf("Pip", 3), elf("Wren", 4), elf("Tilly", 1)]),
        2
    );
}

#[test]
fn pages_once_with_the_lowest_level() {
    let mut levels = Vec::new();
    run(
        vec![reading("north", 9), reading("north", 4)],
        &[elf("Pip", 3)],
        |_, alert| {
            levels.push(alert.level);
            Ok(())
        },
    );
    assert_eq!(levels, [4]);
}

#[test]
fn reads_sensors_once_for_the_whole_shift() {
    let mut reads = 0;
    let store = || {
        reads += 1;
        Ok(vec![reading("north", 5)])
    };
    LeakAlerts::new(store, |_, _| Ok(()), "test-key", fixed_time)
        .alerts_for("north", &[elf("Pip", 3), elf("Wren", 4), elf("Bo", 3)])
        .unwrap();
    assert_eq!(reads, 1);
}

#[test]
fn stamps_the_alert_with_clock_time_even_if_the_pager_is_slow() {
    let alerts = run(vec![reading("north", 5)], &[elf("Pip", 3)], |_, _| {
        std::thread::sleep(Duration::from_millis(200));
        Ok(())
    });
    assert_eq!(alerts[0].at, fixed_time());
}

#[test]
fn keeps_paging_after_a_failure() {
    let mut paged = Vec::new();
    let reported = run(
        vec![reading("north", 5)],
        &[elf("Pip", 3), elf("Wren", 4)],
        |_, alert| {
            if alert.elf == "Pip" {
                return Err(io::Error::other("pager offline"));
            }
            paged.push(alert.clone());
            Ok(())
        },
    );
    assert_eq!(
        paged.iter().map(|a| a.elf.as_str()).collect::<Vec<_>>(),
        ["Wren"]
    );
    assert_eq!(reported, paged);
}

#[test]
fn leaves_a_gap_between_pages() {
    let mut times = Vec::new();
    run(
        vec![reading("north", 5)],
        &[elf("Pip", 3), elf("Wren", 4)],
        |_, _| {
            times.push(Instant::now());
            Ok(())
        },
    );
    assert!(times[1] - times[0] >= Duration::from_millis(190));
}
