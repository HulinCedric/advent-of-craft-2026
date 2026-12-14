mod common;

use common::{FixedClock, flight, hours_ago, now, reindeer};
use sleigh_team::fitness::ReindeerFitness;
use sleigh_team::model::Flight;

fn can_fly(flights: Vec<Flight>) -> bool {
    ReindeerFitness::new(FixedClock(now())).can_fly(&reindeer("Dasher", true, flights))
}

#[test]
fn healthy_reindeer_can_fly() {
    assert!(can_fly(vec![]));
}

#[test]
fn sick_reindeer_cannot_fly() {
    assert!(!ReindeerFitness::new(FixedClock(now())).can_fly(&reindeer("Comet", false, vec![])));
}

#[test]
fn a_reindeer_that_flew_exactly_8_hours_can_fly() {
    assert!(can_fly(vec![flight(hours_ago(10, 0), hours_ago(2, 0))]));
}

#[test]
fn a_reindeer_that_flew_more_than_8_hours_must_rest() {
    assert!(!can_fly(vec![flight(hours_ago(11, 0), hours_ago(2, 0))]));
}

#[test]
fn minutes_add_up_across_flights() {
    let long_tour = flight(hours_ago(12, 0), hours_ago(12, 470));
    let short_hop = flight(hours_ago(2, 0), hours_ago(2, 50));

    assert!(!can_fly(vec![long_tour, short_hop]));
}

#[test]
fn only_the_part_of_a_flight_inside_the_last_24_hours_counts() {
    let late_last_night = flight(hours_ago(26, 0), hours_ago(23, 0));
    let this_morning = flight(hours_ago(10, 0), hours_ago(10, 450));

    assert!(!can_fly(vec![late_last_night, this_morning]));
}

#[test]
fn a_flight_that_ended_more_than_24_hours_ago_does_not_count() {
    assert!(can_fly(vec![flight(hours_ago(40, 0), hours_ago(30, 0))]));
}
