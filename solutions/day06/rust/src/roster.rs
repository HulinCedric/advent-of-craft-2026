use std::fs;

pub struct Elf {
    pub name: String,
    pub workshop: String,
    pub role: String,
    pub shift: String,
}

pub struct Workshop {
    pub name: String,
    pub kind: String,
    pub capacity_litres: i32,
}

pub struct Roster {
    pub elves: Vec<Elf>,
    pub workshops: Vec<Workshop>,
}

impl Roster {
    pub fn load() -> Self {
        let elves = fs::read_to_string("data/elves.csv").expect("missing elves.csv");
        let workshops = fs::read_to_string("data/workshops.csv").expect("missing workshops.csv");
        Self {
            elves: elves
                .lines()
                .skip(1)
                .map(|row| {
                    let columns: Vec<_> = row.split(',').collect();
                    Elf {
                        name: columns[0].into(),
                        workshop: columns[1].into(),
                        role: columns[2].into(),
                        shift: columns[3].into(),
                    }
                })
                .collect(),
            workshops: workshops
                .lines()
                .skip(1)
                .map(|row| {
                    let columns: Vec<_> = row.split(',').collect();
                    Workshop {
                        name: columns[0].into(),
                        kind: columns[1].into(),
                        capacity_litres: columns[2].parse().expect("invalid capacity"),
                    }
                })
                .collect(),
        }
    }
}
