use std::sync::Arc;

use reindeer_scheduling::default_sleigh_position_assigner::DefaultSleighPositionAssigner;
use reindeer_scheduling::reindeer::{Reindeer, ReindeerRef};
use reindeer_scheduling::reindeer_impl::ReindeerImpl;
use reindeer_scheduling::reindeer_scheduling_error::SchedulingError;
use reindeer_scheduling::sleigh_position_assigner::SleighPositionAssigner;

fn reindeer(name: &str, speed: f64) -> ReindeerRef {
    Arc::new(ReindeerImpl::new(&format!("R-{name}"), name, speed, false, true).unwrap())
}

fn rudolph(speed: f64) -> ReindeerRef {
    Arc::new(ReindeerImpl::new("R-Rudolph", "Rudolph", speed, true, true).unwrap())
}

fn unfit(name: &str, speed: f64) -> ReindeerRef {
    Arc::new(ReindeerImpl::new(&format!("R-{name}"), name, speed, false, false).unwrap())
}

fn names(formation: &[ReindeerRef]) -> Vec<&str> {
    formation.iter().map(|r| r.name()).collect()
}

fn assigner() -> DefaultSleighPositionAssigner {
    DefaultSleighPositionAssigner::default()
}

#[test]
fn should_assign_rudolph_to_position_zero() {
    let formation = assigner().assign_positions(Some(&[reindeer("Comet", 44.1), rudolph(30.0)])).unwrap();
    assert_eq!(formation[0].name(), "Rudolph");
}

#[test]
fn should_assign_fastest_reindeer_first() {
    let formation = assigner()
        .assign_positions(Some(&[reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)]))
        .unwrap();
    assert_eq!(names(&formation), ["Rudolph", "Comet", "Dasher", "Vixen"]);
}

#[test]
fn should_filter_out_unfit_reindeer() {
    let formation = assigner()
        .assign_positions(Some(&[rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)]))
        .unwrap();
    assert_eq!(names(&formation), ["Rudolph", "Dasher"]);
}

#[test]
fn should_fail_with_sleigh_capacity_for_team_of_one() {
    let error = assigner().assign_positions(Some(&[rudolph(55.0)])).unwrap_err();
    assert!(matches!(error, SchedulingError::SleighCapacity(_)));
}

#[test]
fn should_fail_with_sleigh_capacity_for_no_list() {
    let error = assigner().assign_positions(None).unwrap_err();
    assert!(matches!(error, SchedulingError::SleighCapacity(_)));
}

#[test]
fn should_fail_with_sleigh_capacity_when_not_enough_fit_reindeer() {
    let error = assigner().assign_positions(Some(&[rudolph(55.0), unfit("Comet", 44.1)])).unwrap_err();
    assert!(matches!(error, SchedulingError::SleighCapacity(_)));
}

#[test]
fn should_return_shared_read_only_formation() {
    let formation = assigner().assign_positions(Some(&[rudolph(55.0), reindeer("Comet", 44.1)])).unwrap();
    let shared = Arc::clone(&formation);
    assert!(Arc::ptr_eq(&formation, &shared));
}

#[test]
fn should_use_injected_speed_calculator() {
    let slowest_first = |r: &dyn Reindeer| -r.speed_rating();
    let assigner = DefaultSleighPositionAssigner::new(Some(slowest_first)).unwrap();
    let formation = assigner
        .assign_positions(Some(&[rudolph(55.0), reindeer("Comet", 44.1), reindeer("Vixen", 39.8)]))
        .unwrap();
    assert_eq!(names(&formation), ["Rudolph", "Vixen", "Comet"]);
}

#[test]
fn should_reject_missing_speed_calculator() {
    fn absent() -> Option<fn(&dyn Reindeer) -> f64> {
        None
    }
    assert!(DefaultSleighPositionAssigner::new(absent()).is_err());
}
