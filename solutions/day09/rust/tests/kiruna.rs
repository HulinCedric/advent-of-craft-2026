mod common;

use common::a_destination;
use delivery_service::{DeliveryLedger, DeliveryPlanner, Destination, Gift};

#[test]
fn loads_a_sleigh_for_a_parcel_to_kiruna_at_exactly_500_km() {
    let mut planner = DeliveryPlanner::new(DeliveryLedger::new(2026, 12, 24));

    planner.choose_delivery_method(Some(&Gift::new("G042", "Wooden train", 1200, false)), Some(&Destination::new("Kiruna", 500, false, false)));

    assert_eq!(planner.ledger().lines(), vec!["2026-12-24;G042;SLG", "2026-12-24;G042;TRK_MAGIC"]);
}

#[test]
fn destination_is_near_keeps_the_workshop_map_limit() {
    assert!(!Destination::new("Kiruna", 500, false, false).is_near());
}

#[test]
fn kiruna_is_near_for_deliveries() {
    assert!(a_destination().at(500).build().is_near_for_deliveries());
}
