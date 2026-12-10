use std::fs;
use std::path::PathBuf;

use delivery_service::{DeliveryLedger, DeliveryPlanner, Destination, Gift};

const WEIGHTS: [i32; 7] = [0, 600, 999, 1000, 1200, 30000, 30001];
const DISTANCES: [i32; 5] = [120, 499, 500, 501, 4200];
const WATERS: [(bool, bool); 4] = [(false, false), (true, false), (false, true), (true, true)];

#[test]
fn pins_the_deliveries_of_the_night() {
    let mut planner = DeliveryPlanner::new(DeliveryLedger::new(2026, 12, 24));
    let mut report = String::new();
    let mut number = 0;

    for digital in [false, true] {
        for weight in WEIGHTS {
            for destination in destinations() {
                number += 1;
                let gift = Gift::new(&format!("G{number:03}"), "Gift", weight, digital);
                let before = planner.ledger().lines().len();
                planner.choose_delivery_method(Some(&gift), destination.as_ref());
                let codes: Vec<String> = planner.ledger().lines()[before..]
                    .iter()
                    .map(|line| line.split(';').nth(2).unwrap_or_default().to_string())
                    .collect();
                report += &format!(
                    "{} digital={} weight={} -> {} : {}\n",
                    gift.id(),
                    capitalized(digital),
                    weight,
                    describe(destination.as_ref()),
                    codes.join(",")
                );
            }
        }
    }
    let totals: Vec<String> = planner.ledger().count_by_code().iter().map(|(code, count)| format!("{code}={count}")).collect();
    report += &(totals.join(", ") + "\n");

    verify(&report);
}

fn destinations() -> Vec<Option<Destination>> {
    let cities = DISTANCES
        .iter()
        .flat_map(|&distance| WATERS.iter().map(move |&(sea, ocean)| Some(Destination::new("City", distance, sea, ocean))));
    std::iter::once(None).chain(cities).collect()
}

fn describe(destination: Option<&Destination>) -> String {
    match destination {
        None => "nowhere".to_string(),
        Some(destination) => format!(
            "{}km sea={} ocean={}",
            destination.distance_km(),
            capitalized(destination.crosses_sea()),
            capitalized(destination.crosses_ocean())
        ),
    }
}

fn capitalized(value: bool) -> &'static str {
    if value { "True" } else { "False" }
}

fn verify(received: &str) {
    let folder = PathBuf::from(env!("CARGO_MANIFEST_DIR")).join("tests");
    let approved_file = folder.join("delivery_night.approved.txt");
    let received_file = folder.join("delivery_night.received.txt");
    let approved = fs::read_to_string(&approved_file).unwrap_or_default();
    if approved != received {
        fs::write(&received_file, received).expect("the received file can be written");
        panic!("The night changed: compare {} with {}", received_file.display(), approved_file.display());
    }
    let _ = fs::remove_file(&received_file);
}
