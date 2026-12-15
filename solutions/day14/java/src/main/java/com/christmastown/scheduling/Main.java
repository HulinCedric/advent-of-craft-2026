package com.christmastown.scheduling;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<Reindeer> formation = ReindeerScheduler.formation(ReindeerScheduler.STANDARD_TEAM);
        System.out.println("=== Sleigh Formation ===");
        for (int i = 0; i < formation.size(); i++) {
            Reindeer r = formation.get(i);
            String label = (i == 0) ? " [LEAD]" : "";
            System.out.printf("  Position %d: %-10s (%.1f mph)%s%n", i + 1, r.name(), r.speed(), label);
        }
    }
}
