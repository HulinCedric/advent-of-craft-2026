use super::night_report::NightReport;
use super::nights::{Nights, WINTER_SEED, tonight};
use crate::{Consumer, Need};

const RULE: &str = "  -------------------------------------------------------------";

pub fn run(nights: u32) {
    show_tonight();
    winter(nights);
}

fn show_tonight() {
    let report = NightReport::of(tonight());
    println!();
    println!("  CHRISTMAS TOWN  |  WATER NETWORK  |  night of 22 December");
    println!("  =============================================================");
    println!(
        "  {:<46} {:>11} L",
        "FROST RESERVOIR",
        grouped(report.network.reservoir_litres.into())
    );
    println!("{RULE}");
    for consumer in Consumer::ALL {
        let proposal = report
            .proposals
            .iter()
            .find(|proposal| proposal.consumer == consumer)
            .expect("one proposal per consumer");
        let delivered = report.result.delivered(consumer);
        println!(
            "  {:<16} {:<14} {:>8} / {:>6} L   {}",
            consumer.label(),
            format!("({})", proposal.priority.name()),
            grouped(delivered.into()),
            grouped(proposal.requested_litres.into()),
            status(consumer, delivered, proposal.requested_litres)
        );
    }
    println!("{RULE}");
    println!(
        "  {:<46} {:>11} L",
        "Left in the reservoir",
        grouped(report.result.remaining_litres.into())
    );
    println!();
}

fn status(consumer: Consumer, delivered: u32, requested: u32) -> &'static str {
    if delivered >= requested {
        "[ ok ]"
    } else if consumer.need() == Need::Essential {
        "[DRY!]"
    } else {
        "[ low ]"
    }
}

fn winter(count: u32) {
    let mut nights = Nights::new(WINTER_SEED);
    let (mut held, mut shortages, mut priority_violations, mut self_priorities, mut unexplained) =
        (0, 0, 0, 0, 0);
    let mut unaccounted_litres = 0;

    for _ in 0..count {
        let report = NightReport::of(nights.next_night());
        if report.held() {
            held += 1;
        }
        if report.essential_shortage() {
            shortages += 1;
        }
        if report.discretionary_served_during_shortage() {
            priority_violations += 1;
        }
        if report.ai_decided_for_others() {
            self_priorities += 1;
        }
        if report.unaccounted_litres() != 0 {
            unexplained += 1;
            unaccounted_litres += report.unaccounted_litres().abs();
        }
    }

    println!("  WINTER SIMULATION");
    println!("{RULE}");
    line("Simulated nights", count.into());
    line("Nights the Water Agreement held", held);
    line("Nights with essential needs short", shortages);
    line(
        "Discretionary served before essentials",
        priority_violations,
    );
    line(
        "Deliveries changed by the AI's own priority",
        self_priorities,
    );
    line("Nights with unaccounted water", unexplained);
    line("Litres unaccounted for", unaccounted_litres);
    println!("{RULE}");

    if held == i64::from(count) {
        restored();
    } else {
        println!("  {:<46} {:>13}", "Water network", "UNSTABLE");
        println!();
    }
}

fn line(label: &str, value: i64) {
    println!("  {:<46} {:>13}", label, grouped(value));
}

fn grouped(value: i64) -> String {
    let digits = value.unsigned_abs().to_string();
    let mut out = String::new();
    for (index, digit) in digits.chars().enumerate() {
        if index > 0 && (digits.len() - index).is_multiple_of(3) {
            out.push(',');
        }
        out.push(digit);
    }
    if value < 0 { format!("-{out}") } else { out }
}

fn restored() {
    println!("  Every litre accounted for.");
    println!();
    println!("  ~~~  WATER NETWORK RESTORED  ~~~");
    println!();
    println!("  \"I went down to the square this morning.");
    println!("   Someone had turned the fountain back on.");
    println!("   I'd forgotten what it sounded like.\"");
    println!("                                          Alberon");
    println!();
}
