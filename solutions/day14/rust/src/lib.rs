use std::io::{self, Write};

#[derive(Debug, Clone, PartialEq)]
pub struct Reindeer {
    pub name: &'static str,
    pub speed: f64,
    pub fit_for_duty: bool,
}

pub fn standard_team() -> Vec<Reindeer> {
    [
        ("Rudolph", 55.0),
        ("Comet", 44.1),
        ("Prancer", 43.2),
        ("Dasher", 42.5),
        ("Donner", 42.0),
        ("Blitzen", 41.7),
        ("Dancer", 41.0),
        ("Cupid", 40.5),
        ("Vixen", 39.8),
    ]
    .into_iter()
    .map(|(name, speed)| Reindeer { name, speed, fit_for_duty: true })
    .collect()
}

pub fn formation(team: &[Reindeer]) -> Result<Vec<Reindeer>, String> {
    if !(2..=9).contains(&team.len()) {
        return Err(format!("Team size must be 2-9, got: {}", team.len()));
    }
    let mut formation: Vec<Reindeer> = team.iter().filter(|r| r.fit_for_duty).cloned().collect();
    formation.sort_by(|a, b| (a.name != "Rudolph").cmp(&(b.name != "Rudolph")).then(b.speed.total_cmp(&a.speed)));
    if formation.len() < 2 {
        return Err(format!("Not enough fit reindeer for duty, got: {}", formation.len()));
    }
    Ok(formation)
}

pub fn print_formation(out: &mut impl Write) -> io::Result<()> {
    let formation = formation(&standard_team()).map_err(io::Error::other)?;
    writeln!(out, "=== Sleigh Formation ===")?;
    for (i, r) in formation.iter().enumerate() {
        let label = if i == 0 { " [LEAD]" } else { "" };
        writeln!(out, "  Position {}: {:<10} ({:.1} mph){}", i + 1, r.name, r.speed, label)?;
    }
    Ok(())
}
