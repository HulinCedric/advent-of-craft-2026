use delivery_service::{DeliveryLedger, DeliveryPlanner, Destination, Gift};

fn planner() -> DeliveryPlanner {
    DeliveryPlanner::new(DeliveryLedger::new(2026, 12, 24))
}

#[test]
fn sends_a_digital_gift_by_email() {
    let mut planner = planner();

    planner.choose_delivery_method(Some(&Gift::new("G001", "E-book", 0, true)), Some(&Destination::new("Paris", 2400, false, false)));

    assert!(planner.ledger().lines().contains(&"2026-12-24;G001;EML".to_string()));
}

#[test]
fn sends_a_light_gift_to_a_near_city_by_classic_sleigh() {
    let mut planner = planner();

    planner.choose_delivery_method(Some(&Gift::new("G002", "Teddy bear", 600, false)), Some(&Destination::new("Rovaniemi", 120, false, false)));

    assert!(planner.ledger().lines().contains(&"2026-12-24;G002;SLG".to_string()));
}

#[test]
fn sends_a_gift_across_the_ocean_by_magic_sleigh() {
    let mut planner = planner();

    planner.choose_delivery_method(Some(&Gift::new("G003", "Kite", 900, false)), Some(&Destination::new("Montréal", 4200, false, true)));

    assert!(planner.ledger().find_last_code("G003").is_some());
    assert!(planner.ledger().lines().contains(&"2026-12-24;G003;SLG_MAGIC".to_string()));
}
