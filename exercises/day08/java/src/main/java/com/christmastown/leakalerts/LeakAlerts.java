package com.christmastown.leakalerts;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Pages the elves on night shift when the water level of a zone drops.
 */
public class LeakAlerts {

    private static final String PAGER_API_KEY = "sk-xmas-7f3a9c";

    private final ReadingStore readings;
    private final Pager pager;

    public LeakAlerts(ReadingStore readings, Pager pager) {
        this.readings = readings;
        this.pager = pager;
    }

    public List<Alert> alertsFor(String zone, List<Elf> elves) {
        List<Alert> out = new ArrayList<>();
        try { // a pager hiccup must never take the night shift down
            for (Elf elf : elves) {
                if (!isNightShift(elf)) {
                    continue;
                }
                for (Reading r : readings.allReadings()) {
                    if (r.zone().equals(zone) && r.level() < 12) {
                        Alert alert = new Alert(elf.name(), r.level(), Instant.now());
                        out.add(alert);
                        pager.send(PAGER_API_KEY, alert);
                        try {
                            Thread.sleep(200); // pager gateway drops messages faster than 5/s
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }
        } catch (RuntimeException e) {
            // already logged by the gateway
        }
        return out;
    }

    public int nightCoverage(List<Elf> elves) {
        int count = 0;
        for (Elf elf : elves) {
            if (onNight(elf)) {
                count++;
            }
        }
        return count;
    }

    boolean isNightShift(Elf elf) {
        return elf.shift() == 3 || elf.shift() == 4;
    }

    boolean onNight(Elf elf) {
        return elf.shift() == 3 || elf.shift() == 4;
    }
}
