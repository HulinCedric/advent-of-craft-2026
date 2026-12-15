use reindeer_scheduling::{Reindeer, formation, standard_team};

fn fit(name: &'static str, speed: f64) -> Reindeer {
    Reindeer { name, speed, fit_for_duty: true }
}

fn unfit(name: &'static str, speed: f64) -> Reindeer {
    Reindeer { name, speed, fit_for_duty: false }
}

fn names(team: &[Reindeer]) -> Vec<&'static str> {
    formation(team).unwrap().iter().map(|r| r.name).collect()
}

#[test]
fn rudolph_leads_even_when_he_is_not_the_fastest() {
    assert_eq!(names(&[fit("Comet", 44.1), fit("Rudolph", 30.0)])[0], "Rudolph");
}

#[test]
fn the_others_fly_fastest_first() {
    assert_eq!(
        names(&[fit("Vixen", 39.8), fit("Rudolph", 55.0), fit("Comet", 44.1), fit("Dasher", 42.5)]),
        ["Rudolph", "Comet", "Dasher", "Vixen"]
    );
}

#[test]
fn unfit_reindeer_stay_in_the_stable() {
    assert_eq!(names(&[fit("Rudolph", 55.0), unfit("Comet", 44.1), fit("Dasher", 42.5)]), ["Rudolph", "Dasher"]);
}

#[test]
fn a_team_of_one_is_refused() {
    assert_eq!(formation(&[fit("Rudolph", 55.0)]), Err("Team size must be 2-9, got: 1".to_string()));
}

#[test]
fn a_team_of_ten_is_refused() {
    let mut team = standard_team();
    team.push(fit("Olive", 38.0));
    assert_eq!(formation(&team), Err("Team size must be 2-9, got: 10".to_string()));
}

#[test]
fn a_team_needs_two_fit_reindeer() {
    assert_eq!(
        formation(&[fit("Rudolph", 55.0), unfit("Comet", 44.1)]),
        Err("Not enough fit reindeer for duty, got: 1".to_string())
    );
}
