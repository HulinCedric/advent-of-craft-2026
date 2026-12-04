use toy_workshop_quota::adjustment::Adjustment;
use toy_workshop_quota::workshop_quota::workshops_under_quota;

fn adj(workshop: &str, units: i32) -> Adjustment {
    Adjustment::new(workshop, units)
}

#[test]
fn a_workshop_that_produced_less_than_fifty_units_is_under_quota() {
    assert_eq!(vec!["Doll Shop"], workshops_under_quota(&[adj("Doll Shop", 30)]));
}

#[test]
fn a_workshop_that_produced_fifty_units_is_not_under_quota() {
    assert_eq!(Vec::<String>::new(), workshops_under_quota(&[adj("Doll Shop", 50)]));
}

// TODO: scenario - workshops under quota come out sorted by name: Train Shop 10, Doll Shop 20, Kite Shop 30 -> Doll Shop, Kite Shop, Train Shop
// TODO: scenario - adjustments of the same workshop are added up, returns (negative units) included: Train Shop 30, Kite Shop 60, Train Shop 30, Kite Shop -25 -> Kite Shop
