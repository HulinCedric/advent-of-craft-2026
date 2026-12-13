package com.christmastown.scheduling;

import java.util.List;

/**
 * Entry point demonstrating the reindeer scheduling system.
 */
public class Main {

    public static void main(String[] args) {
        ReindeerSchedulerService service = new ReindeerSchedulerService();

        SchedulingResult result = service.scheduleStandardTeam();

        if (result.isSuccess()) {
            System.out.println("=== Sleigh Formation ===");
            List<Reindeer> formation = result.getFormation();
            for (int i = 0; i < formation.size(); i++) {
                Reindeer r = formation.get(i);
                String label = (i == 0) ? " [LEAD]" : "";
                System.out.printf("  Position %d: %-10s (%.1f mph)%s%n",
                        i + 1, r.getName(), r.getSpeedRating(), label);
            }
        } else {
            System.err.println("Scheduling failed: " + result.getErrorMessage());
        }
    }
}
