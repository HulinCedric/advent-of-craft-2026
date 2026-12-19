// The Chimney Registry command line.
//   cargo run -- seed                                rebuild last night's registry and tonight's routes in data/
//   cargo run -- tidy [--dry-run] [--rules <file>]   apply the rules of tidy-rules.sql
//   cargo run -- undo [<run>]                        bring back the rows of one tidy run (default: the latest)
//   cargo run -- verify [--restore-check]            replay tonight's sleigh routes
use std::env;
use std::process::ExitCode;

use chimney_registry::db::{open_registry, registry_file};
use chimney_registry::seed::seed;
use chimney_registry::tidy::{tidy, undo_tidy};
use chimney_registry::verify::{replay_routes, restore_check};

fn option<'a>(args: &'a [String], name: &str) -> Option<&'a str> {
    let i = args.iter().position(|a| a == name)?;
    args.get(i + 1).map(String::as_str)
}

fn run(args: &[String]) -> Result<u8, Box<dyn std::error::Error>> {
    let (command, rest) = match args.split_first() {
        Some((command, rest)) => (Some(command.as_str()), rest),
        None => (None, &[][..]),
    };
    let flag = |name: &str| rest.iter().any(|a| a == name);
    match command {
        Some("seed") => {
            seed()?;
            Ok(0)
        }
        Some("tidy") => {
            let db = open_registry()?;
            tidy(&db, option(rest, "--rules").unwrap_or("tidy-rules.sql"), flag("--dry-run"))?;
            Ok(0)
        }
        Some("undo") => {
            undo_tidy(&open_registry()?, rest.first().map(String::as_str))?;
            Ok(0)
        }
        Some("verify") => {
            let routes_ok = replay_routes(&open_registry()?)?;
            let restorable = if flag("--restore-check") { restore_check(&registry_file())? } else { true };
            Ok(if routes_ok && restorable { 0 } else { 1 })
        }
        _ => {
            println!("usage: cargo run -- seed | tidy [--dry-run] [--rules <file>] | undo [<run>] | verify [--restore-check]");
            Ok(if command.is_some() { 1 } else { 0 })
        }
    }
}

fn main() -> ExitCode {
    let args: Vec<String> = env::args().skip(1).collect();
    match run(&args) {
        Ok(code) => ExitCode::from(code),
        Err(e) => {
            eprintln!("{e}");
            ExitCode::FAILURE
        }
    }
}
