use std::sync::Arc;

use reindeer_scheduling::reindeer::ReindeerRef;
use reindeer_scheduling::reindeer_impl::ReindeerImpl;
use reindeer_scheduling::reindeer_scheduling_error::SchedulingError;
use reindeer_scheduling::scheduling_result::SchedulingResult;

fn dasher() -> Arc<[ReindeerRef]> {
    Arc::from([Arc::new(ReindeerImpl::new("R-001", "Dasher", 42.5, false, true).unwrap()) as ReindeerRef])
}

#[test]
fn should_be_successful_when_created_with_success() {
    assert!(SchedulingResult::success(dasher()).is_success());
}

#[test]
fn should_not_be_successful_when_created_with_failure() {
    assert!(!SchedulingResult::failure("boom").is_success());
}

#[test]
fn should_return_error_message_when_failed() {
    assert_eq!(SchedulingResult::failure("boom").error_message(), Some("boom"));
}

#[test]
fn should_return_formation_or_err_when_successful() {
    let result = SchedulingResult::success(dasher());
    assert_eq!(result.formation_or_err().unwrap()[0].name(), "Dasher");
}

#[test]
fn should_return_err_from_formation_or_err_when_failed() {
    let result = SchedulingResult::failure("boom");
    assert!(matches!(result.formation_or_err(), Err(SchedulingError::Scheduling(_))));
}

#[test]
fn should_format_success_display() {
    assert_eq!(SchedulingResult::success(dasher()).to_string(), "SchedulingResult[SUCCESS, formation=1 reindeer]");
}
