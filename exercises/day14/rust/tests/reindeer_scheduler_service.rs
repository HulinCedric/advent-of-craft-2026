use std::sync::{Arc, Mutex};

use reindeer_scheduling::default_sleigh_position_assigner::DefaultSleighPositionAssigner;
use reindeer_scheduling::reindeer::ReindeerRef;
use reindeer_scheduling::reindeer_builder::ReindeerBuilder;
use reindeer_scheduling::reindeer_factory::ReindeerFactory;
use reindeer_scheduling::reindeer_scheduler_service::ReindeerSchedulerService;
use reindeer_scheduling::scheduling_event::EventType;
use reindeer_scheduling::scheduling_event_publisher::SchedulingEventPublisher;
use reindeer_scheduling::scheduling_result::SchedulingResult;

fn service() -> (ReindeerSchedulerService, Arc<Mutex<Vec<EventType>>>) {
    let events = Arc::new(Mutex::new(Vec::new()));
    let publisher = Arc::new(SchedulingEventPublisher::new());
    let recorded = Arc::clone(&events);
    publisher
        .register_listener(Some(Box::new(move |event| {
            recorded.lock().unwrap().push(event.event_type);
            Ok(())
        })))
        .unwrap();
    let service = ReindeerSchedulerService::new(Some(Box::new(DefaultSleighPositionAssigner::default())), publisher).unwrap();
    (service, events)
}

fn reindeer(name: &str, speed: f64) -> ReindeerRef {
    ReindeerBuilder::a_reindeer().with_identifier(&format!("R-{name}")).with_name(name).with_speed_rating(speed).build().unwrap()
}

fn rudolph(speed: f64) -> ReindeerRef {
    ReindeerBuilder::a_reindeer()
        .with_identifier("R-Rudolph").with_name("Rudolph").with_speed_rating(speed).as_lead_reindeer().build().unwrap()
}

fn unfit(name: &str, speed: f64) -> ReindeerRef {
    ReindeerBuilder::a_reindeer()
        .with_identifier(&format!("R-{name}")).with_name(name).with_speed_rating(speed).unfit_for_duty().build().unwrap()
}

fn names(result: &SchedulingResult) -> Vec<&str> {
    result.formation().iter().map(|r| r.name()).collect()
}

#[test]
fn should_place_rudolph_in_lead_even_when_he_is_not_the_fastest() {
    let result = service().0.schedule_team(Some(&[reindeer("Comet", 44.1), rudolph(30.0)]));
    assert_eq!(names(&result)[0], "Rudolph");
}

#[test]
fn should_place_the_others_fastest_first() {
    let result = service()
        .0
        .schedule_team(Some(&[reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)]));
    assert_eq!(names(&result), ["Rudolph", "Comet", "Dasher", "Vixen"]);
}

#[test]
fn should_leave_unfit_reindeer_out_of_the_formation() {
    let result = service().0.schedule_team(Some(&[rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)]));
    assert_eq!(names(&result), ["Rudolph", "Dasher"]);
}

#[test]
fn should_refuse_a_team_of_one() {
    assert!(!service().0.schedule_team(Some(&[rudolph(55.0)])).is_success());
}

#[test]
fn should_refuse_a_team_of_ten() {
    let mut team = ReindeerFactory::create_standard_team().to_vec();
    team.push(reindeer("Olive", 38.0));
    assert!(!service().0.schedule_team(Some(&team)).is_success());
}

#[test]
fn should_refuse_a_team_with_fewer_than_two_fit_reindeer() {
    assert!(!service().0.schedule_team(Some(&[rudolph(55.0), unfit("Comet", 44.1)])).is_success());
}

#[test]
fn should_schedule_standard_team_successfully() {
    assert!(service().0.schedule_standard_team().is_success());
}

#[test]
fn should_schedule_standard_team_of_nine() {
    assert_eq!(service().0.schedule_standard_team().formation().len(), 9);
}

#[test]
fn should_return_error_message_when_team_is_too_small() {
    let result = service().0.schedule_team(Some(&[rudolph(55.0)]));
    assert_eq!(result.error_message(), Some("Team size must be between 2 and 9, got: 1"));
}

#[test]
fn should_publish_success_event_when_scheduling_succeeds() {
    let (service, events) = service();
    service.schedule_standard_team();
    assert_eq!(events.lock().unwrap()[0], EventType::Success);
}

#[test]
fn should_publish_failed_event_when_scheduling_fails() {
    let (service, events) = service();
    service.schedule_team(Some(&[rudolph(55.0)]));
    assert_eq!(events.lock().unwrap()[0], EventType::Failed);
}

#[test]
fn should_return_failure_for_no_team() {
    assert!(!service().0.schedule_team(None).is_success());
}

#[test]
fn should_reject_missing_position_assigner() {
    assert!(ReindeerSchedulerService::new(None, Arc::new(SchedulingEventPublisher::new())).is_err());
}
