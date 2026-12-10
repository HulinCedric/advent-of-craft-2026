mod common;

use common::{a_destination, a_digital_gift, a_parcel};
use delivery_service::{DeliveryLedger, DeliveryPlanner, Destination, Gift};

fn planner() -> DeliveryPlanner {
    DeliveryPlanner::new(DeliveryLedger::new(2026, 12, 24))
}

fn ledger_lines_of(gift: &Gift, codes: &[&str]) -> Vec<String> {
    codes.iter().map(|code| format!("2026-12-24;{};{}", gift.id(), code)).collect()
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
    let parcel = a_parcel().weighing(1200).build();

    planner.choose_delivery_method(Some(&parcel), Some(&a_destination().at(120).build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&parcel, &["SLG", "TRK_MAGIC"]));
}

#[test]
fn sends_a_gift_across_the_ocean_by_magic_sleigh() {
    let mut planner = planner();

    planner.choose_delivery_method(Some(&Gift::new("G003", "Kite", 900, false)), Some(&Destination::new("Montréal", 4200, false, true)));

    assert!(planner.ledger().find_last_code("G003").is_some());
    assert!(planner.ledger().lines().contains(&"2026-12-24;G003;SLG_MAGIC".to_string()));
}

#[test]
fn flies_a_parcel_under_1_kg_to_a_near_city_by_drone() {
    let mut planner = planner();
    let parcel = a_parcel().weighing(600).build();

    planner.choose_delivery_method(Some(&parcel), Some(&a_destination().at(120).build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&parcel, &["DRN", "TRK_MAGIC"]));
}

#[test]
fn flies_a_parcel_of_999_g_to_kiruna_at_exactly_500_km() {
    let mut planner = planner();
    let parcel = a_parcel().weighing(999).build();

    planner.choose_delivery_method(Some(&parcel), Some(&a_destination().at(500).build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&parcel, &["DRN", "TRK_MAGIC"]));
}

#[test]
fn flies_a_parcel_of_0_g_by_drone() {
    let mut planner = planner();
    let parcel = a_parcel().weighing(0).build();

    planner.choose_delivery_method(Some(&parcel), Some(&a_destination().at(120).build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&parcel, &["DRN", "TRK_MAGIC"]));
}

#[test]
fn keeps_the_classic_sleigh_for_a_parcel_of_exactly_1_kg() {
    let mut planner = planner();
    let parcel = a_parcel().weighing(1000).build();

    planner.choose_delivery_method(Some(&parcel), Some(&a_destination().at(120).build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&parcel, &["SLG", "TRK_MAGIC"]));
}

#[test]
fn does_not_fly_a_digital_gift() {
    let mut planner = planner();
    let gift = a_digital_gift().weighing(600).build();

    planner.choose_delivery_method(Some(&gift), Some(&a_destination().at(120).build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&gift, &["EML", "SLG", "TRK_MAGIC"]));
}

#[test]
fn does_not_fly_a_parcel_to_a_destination_that_is_not_near() {
    let mut planner = planner();
    let parcel = a_parcel().weighing(600).build();

    planner.choose_delivery_method(Some(&parcel), Some(&a_destination().at(501).build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&parcel, &["TRK_MAGIC"]));
}

#[test]
fn flies_a_parcel_across_the_sea_and_adds_the_magic_sleigh() {
    let mut planner = planner();
    let parcel = a_parcel().weighing(600).build();

    planner.choose_delivery_method(Some(&parcel), Some(&a_destination().at(400).across_the_sea().build()));

    assert_eq!(planner.ledger().lines(), ledger_lines_of(&parcel, &["DRN", "SLG_MAGIC", "TRK_MAGIC"]));
}
