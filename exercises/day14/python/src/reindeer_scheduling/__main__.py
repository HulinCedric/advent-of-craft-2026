"""Entry point demonstrating the reindeer scheduling system."""

import sys

from reindeer_scheduling.reindeer_scheduler_service import ReindeerSchedulerService


def main() -> None:
    service = ReindeerSchedulerService()

    result = service.schedule_standard_team()

    if result.is_success:
        print("=== Sleigh Formation ===")
        formation = result.formation
        for i, r in enumerate(formation):
            label = " [LEAD]" if i == 0 else ""
            print(f"  Position {i + 1}: {r.name:<10} ({r.speed_rating:.1f} mph){label}")
    else:
        print(f"Scheduling failed: {result.error_message}", file=sys.stderr)


if __name__ == "__main__":
    main()
