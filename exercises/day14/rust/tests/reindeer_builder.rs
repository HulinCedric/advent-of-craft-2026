use reindeer_scheduling::reindeer_builder::ReindeerBuilder;
use reindeer_scheduling::reindeer_scheduling_error::SchedulingError;

#[test]
fn should_build_reindeer_with_identifier() {
    let reindeer = ReindeerBuilder::a_reindeer()
        .with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build().unwrap();
    assert_eq!(reindeer.identifier(), "R-001");
}

#[test]
fn should_build_reindeer_with_name() {
    let reindeer = ReindeerBuilder::a_reindeer()
        .with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build().unwrap();
    assert_eq!(reindeer.name(), "Dasher");
}

#[test]
fn should_build_reindeer_with_speed_rating() {
    let reindeer = ReindeerBuilder::a_reindeer()
        .with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build().unwrap();
    assert_eq!(reindeer.speed_rating(), 42.5);
}

#[test]
fn should_not_be_lead_reindeer_by_default() {
    let reindeer = ReindeerBuilder::a_reindeer()
        .with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build().unwrap();
    assert!(!reindeer.is_lead_reindeer());
}

#[test]
fn should_mark_as_lead_reindeer() {
    let reindeer = ReindeerBuilder::a_reindeer()
        .with_identifier("R-001").with_name("Rudolph").with_speed_rating(55.0).as_lead_reindeer().build().unwrap();
    assert!(reindeer.is_lead_reindeer());
}

#[test]
fn should_mark_as_unfit_for_duty() {
    let reindeer = ReindeerBuilder::a_reindeer()
        .with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).unfit_for_duty().build().unwrap();
    assert!(!reindeer.is_fit_for_duty());
}

#[test]
fn should_return_same_builder_for_chaining() {
    let mut builder = ReindeerBuilder::a_reindeer();
    let before: *const ReindeerBuilder = &builder;
    let after: *const ReindeerBuilder = builder.with_name("Dasher");
    assert!(std::ptr::eq(before, after));
}

#[test]
fn should_wrap_validation_error_when_name_is_missing() {
    let error = ReindeerBuilder::a_reindeer().with_identifier("R-001").with_speed_rating(42.5).build().unwrap_err();
    assert!(matches!(error, SchedulingError::Scheduling(_)));
}
