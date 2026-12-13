use std::sync::Arc;

use reindeer_scheduling::absolute_speed_calculator::AbsoluteSpeedCalculator;
use reindeer_scheduling::reindeer::ReindeerRef;
use reindeer_scheduling::reindeer_impl::ReindeerImpl;
use reindeer_scheduling::speed_calculator::SpeedCalculator;

fn reindeer(id: &str, name: &str, speed: f64) -> ReindeerRef {
    Arc::new(ReindeerImpl::new(id, name, speed, false, true).unwrap())
}

#[test]
fn should_return_same_instance_every_time() {
    assert!(std::ptr::eq(AbsoluteSpeedCalculator::instance(), AbsoluteSpeedCalculator::instance()));
}

#[test]
fn should_return_speed_rating_as_effective_speed() {
    let dasher = ReindeerImpl::new("R-001", "Dasher", 42.5, false, true).unwrap();
    assert_eq!(AbsoluteSpeedCalculator::instance().calculate_effective_speed(&dasher), 42.5);
}

#[test]
fn should_sort_fastest_first_with_comparator() {
    let mut team = vec![reindeer("R-001", "Vixen", 39.8), reindeer("R-002", "Comet", 44.1)];
    team.sort_by(AbsoluteSpeedCalculator::instance().to_comparator());
    let names: Vec<&str> = team.iter().map(|r| r.name()).collect();
    assert_eq!(names, ["Comet", "Vixen"]);
}
