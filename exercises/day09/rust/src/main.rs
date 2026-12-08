use delivery_service::{DeliveryLedger, DeliveryPlanner, Destination, Gift};

fn main() {
    let mut planner = DeliveryPlanner::new(DeliveryLedger::new(2026, 12, 24));
    planner.verbose = true;

    planner.choose_delivery_method(Some(&Gift::new("G001", "Wooden train", 1200, false)), Some(&Destination::new("Rovaniemi", 120, false, false)));
    planner.choose_delivery_method(Some(&Gift::new("G002", "Snow globe", 800, false)), Some(&Destination::new("Montréal", 4200, false, true)));
    planner.choose_delivery_method(Some(&Gift::new("G003", "Video game", 0, true)), None);
    planner.choose_delivery_method(Some(&Gift::new("G004", "Rocking horse", 32000, false)), Some(&Destination::new("Tromsø", 380, false, false)));

    for line in planner.ledger().lines() {
        println!("{}", line);
    }
    let counts: Vec<String> = planner.ledger().count_by_code().iter().map(|(code, count)| format!("{}={}", code, count)).collect();
    println!("{}", counts.join(", "));
}
