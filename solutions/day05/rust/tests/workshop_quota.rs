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

#[test]
fn workshops_under_quota_come_out_sorted_by_name() {
    let result = workshops_under_quota(&[adj("Train Shop", 10), adj("Doll Shop", 20), adj("Kite Shop", 30)]);

    assert_eq!(vec!["Doll Shop", "Kite Shop", "Train Shop"], result);
}

#[test]
fn adjustments_of_the_same_workshop_are_added_up_returns_included() {
    let result = workshops_under_quota(&[adj("Train Shop", 30), adj("Kite Shop", 60), adj("Train Shop", 30), adj("Kite Shop", -25)]);

    assert_eq!(vec!["Kite Shop"], result);
}
