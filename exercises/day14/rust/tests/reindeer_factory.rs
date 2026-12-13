use std::sync::Arc;

use reindeer_scheduling::reindeer_factory::ReindeerFactory;

#[test]
fn should_create_standard_team_of_nine() {
    assert_eq!(ReindeerFactory::create_standard_team().len(), 9);
}

#[test]
fn should_create_standard_team_with_rudolph() {
    let team = ReindeerFactory::create_standard_team();
    assert!(team.iter().any(|r| r.name() == "Rudolph"));
}

#[test]
fn should_create_shared_read_only_standard_team() {
    let team = ReindeerFactory::create_standard_team();
    let shared = Arc::clone(&team);
    assert!(Arc::ptr_eq(&team, &shared));
}
