use reindeer_scheduling::reindeer::Reindeer;
use reindeer_scheduling::reindeer_impl::ReindeerImpl;

fn dasher(id: &str) -> ReindeerImpl {
    ReindeerImpl::new(id, "Dasher", 42.5, false, true).unwrap()
}

#[test]
fn should_return_identifier() {
    assert_eq!(dasher("R-001").identifier(), "R-001");
}

#[test]
fn should_return_name() {
    assert_eq!(dasher("R-001").name(), "Dasher");
}

#[test]
fn should_return_speed_rating() {
    assert_eq!(dasher("R-001").speed_rating(), 42.5);
}

#[test]
fn should_return_lead_reindeer_flag() {
    let reindeer = ReindeerImpl::new("R-001", "Rudolph", 55.0, true, true).unwrap();
    assert!(reindeer.is_lead_reindeer());
}

#[test]
fn should_reject_blank_name() {
    assert!(ReindeerImpl::new("R-001", "  ", 42.5, false, true).is_err());
}

#[test]
fn should_reject_zero_speed() {
    assert!(ReindeerImpl::new("R-001", "Dasher", 0.0, false, true).is_err());
}

#[test]
fn should_be_equal_when_identifiers_are_equal() {
    let second = ReindeerImpl::new("R-001", "Dancer", 41.0, false, true).unwrap();
    assert_eq!(dasher("R-001"), second);
}

#[test]
fn should_not_be_equal_when_identifiers_differ() {
    assert_ne!(dasher("R-001"), dasher("R-002"));
}

#[test]
fn should_format_display() {
    assert!(dasher("R-001").to_string().starts_with("Reindeer[id=R-001, name=Dasher"));
}
