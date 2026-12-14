mod common;

use common::{FixedClock, flight, healthy_stable, hours_ago, now, reindeer};
use sleigh_team::fitness::ReindeerFitness;
use sleigh_team::team_planner::TeamPlanner;

fn planner() -> TeamPlanner<FixedClock> {
    TeamPlanner::new(ReindeerFitness::new(FixedClock(now())))
}

#[test]
fn harnesses_nine_reindeer() {
    assert_eq!(planner().harness(&healthy_stable(10)).unwrap().len(), 9);
}

#[test]
fn leaves_a_sick_reindeer_in_the_stable() {
    let comet = reindeer("Comet", false, vec![]);
    let mut stable = vec![comet.clone()];
    stable.extend(healthy_stable(9));
    let team = planner().harness(&stable).unwrap();

    assert!(!team.contains(&comet));
    assert_eq!(team.len(), 9);
}

#[test]
fn leaves_a_tired_reindeer_in_the_stable() {
    let yesterdays_test_tour = flight(hours_ago(20, 0), hours_ago(11, 0));
    let dasher = reindeer("Dasher", true, vec![yesterdays_test_tour]);
    let mut stable = vec![dasher.clone()];
    stable.extend(healthy_stable(9));
    let team = planner().harness(&stable).unwrap();

    assert!(!team.contains(&dasher));
    assert_eq!(team.len(), 9);
}

#[test]
fn refuses_to_leave_with_fewer_than_nine() {
    assert!(planner().harness(&healthy_stable(8)).is_err());
}
