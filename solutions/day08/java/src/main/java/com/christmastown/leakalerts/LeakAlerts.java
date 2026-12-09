package com.christmastown.leakalerts;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Pages the elves on night shift when the water level of a zone drops.
 */
public class LeakAlerts {

    static final int LOW_WATER_LEVEL = 12;
    static final long PAGER_GAP_MILLIS = 200;

    private final ReadingStore readings;
    private final Pager pager;
    private final String pagerApiKey;
    private final Clock clock;

    public LeakAlerts(ReadingStore readings, Pager pager, String pagerApiKey, Clock clock) {
        this.readings = readings;
        this.pager = pager;
        this.pagerApiKey = pagerApiKey;
        this.clock = clock;
    }

    public List<Alert> alertsFor(String zone, List<Elf> elves) {
        Optional<Reading> lowest = readings.allReadings().stream()
                .filter(r -> r.zone().equals(zone) && r.level() < LOW_WATER_LEVEL)
                .min(Comparator.comparingInt(Reading::level));
        if (lowest.isEmpty()) {
            return List.of();
        }
        return pageTheNightShift(elves, lowest.get().level());
    }

    private List<Alert> pageTheNightShift(List<Elf> elves, int level) {
        List<Alert> paged = new ArrayList<>();
        for (Elf elf : elves) {
            if (!elf.isOnNightShift()) {
                continue;
            }
            Alert alert = new Alert(elf.name(), level, clock.instant());
            if (tryToPage(alert)) {
                paged.add(alert);
            }
            waitForPager();
        }
        return paged;
    }

    private boolean tryToPage(Alert alert) {
        try {
            pager.send(pagerApiKey, alert);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public int nightCoverage(List<Elf> elves) {
        return (int) elves.stream().filter(Elf::isOnNightShift).count();
    }

    private void waitForPager() {
        try {
            Thread.sleep(PAGER_GAP_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
