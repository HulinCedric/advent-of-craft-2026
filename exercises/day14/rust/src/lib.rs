//! Reindeer Scheduling Service for the Christmas Town sleigh.

pub mod absolute_speed_calculator;
pub mod default_sleigh_position_assigner;
pub mod invalid_argument;
pub mod reindeer;
pub mod reindeer_builder;
pub mod reindeer_factory;
pub mod reindeer_impl;
pub mod reindeer_scheduler_service;
pub mod reindeer_scheduling_error;
pub mod scheduling_event;
pub mod scheduling_event_listener;
pub mod scheduling_event_publisher;
pub mod scheduling_result;
pub mod sleigh_position_assigner;
pub mod speed_calculator;

use std::io::{self, Write};

use reindeer_scheduler_service::ReindeerSchedulerService;

/// Entry point demonstrating the reindeer scheduling system.
pub fn print_formation(out: &mut impl Write) -> io::Result<()> {
    let service = ReindeerSchedulerService::default();

    let result = service.schedule_standard_team();

    if result.is_success() {
        writeln!(out, "=== Sleigh Formation ===")?;
        let formation = result.formation();
        for (i, r) in formation.iter().enumerate() {
            let label = if i == 0 { " [LEAD]" } else { "" };
            writeln!(out, "  Position {}: {:<10} ({:.1} mph){}", i + 1, r.name(), r.speed_rating(), label)?;
        }
    } else {
        eprintln!("Scheduling failed: {}", result.error_message().unwrap_or_default());
    }
    Ok(())
}
