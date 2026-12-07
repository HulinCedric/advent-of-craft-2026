mod ration_calculator;
mod roster;
mod tank;

use std::{env, process::ExitCode};

use ration_calculator::daily_ration_litres;
use roster::Roster;
use tank::Tank;

fn ration(args: &[String]) -> Result<f64, String> {
    let [name, raw_stock] = args else {
        return Err("usage: ration <elf name> <workshop stock in litres>".into());
    };
    let roster = Roster::load();
    let elf = roster
        .elves
        .iter()
        .find(|elf| elf.name.eq_ignore_ascii_case(name))
        .ok_or_else(|| format!("unknown elf {name}"))?;
    let workshop = roster
        .workshops
        .iter()
        .find(|workshop| workshop.name == elf.workshop)
        .expect("unknown workshop in elves.csv");
    let stock = raw_stock
        .parse()
        .map_err(|_| format!("For input string: \"{raw_stock}\""))?;
    let tank = Tank::new(workshop.capacity_litres, stock)?;
    Ok(daily_ration_litres(elf, workshop, &tank))
}

fn main() -> ExitCode {
    let args: Vec<_> = env::args().skip(1).collect();
    match ration(&args) {
        Ok(litres) => {
            println!("{litres:.1}");
            ExitCode::SUCCESS
        }
        Err(message) => {
            println!("ERROR: {message}");
            ExitCode::FAILURE
        }
    }
}
