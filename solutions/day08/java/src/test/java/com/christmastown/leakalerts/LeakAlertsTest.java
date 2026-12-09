package com.christmastown.leakalerts;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class LeakAlertsTest {

    private static final Instant NOW = Instant.parse("2026-12-01T03:00:00Z");

    private final List<Alert> paged = new ArrayList<>();
    private final List<Long> pagedAtNanos = new ArrayList<>();
    private final Pager pager = (apiKey, alert) -> {
        paged.add(alert);
        pagedAtNanos.add(System.nanoTime());
    };

    private LeakAlerts serviceWith(Reading... readings) {
        return serviceWith(pager, readings);
    }

    private LeakAlerts serviceWith(Pager pager, Reading... readings) {
        return new LeakAlerts(() -> List.of(readings), pager, "test-key", Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void alertsTheNightElfWhenTheLevelIsLow() {
        LeakAlerts service = serviceWith(new Reading("north", 8));

        List<Alert> alerts = service.alertsFor("north", List.of(new Elf("Pip", 3)));

        assertThat(alerts).hasSize(1);
        assertThat(alerts.get(0).elf()).isEqualTo("Pip");
        assertThat(alerts.get(0).level()).isEqualTo(8);
    }

    @Test
    void staysQuietWhenTheLevelIsFine() {
        LeakAlerts service = serviceWith(new Reading("north", 20));

        assertThat(service.alertsFor("north", List.of(new Elf("Pip", 3)))).isEmpty();
    }

    @Test
    void doesNotPageTheDayShift() {
        LeakAlerts service = serviceWith(new Reading("north", 8));

        assertThat(service.alertsFor("north", List.of(new Elf("Tilly", 1)))).isEmpty();
    }

    @Test
    void ignoresReadingsFromOtherZones() {
        LeakAlerts service = serviceWith(new Reading("south", 8));

        assertThat(service.alertsFor("north", List.of(new Elf("Pip", 4)))).isEmpty();
    }

    @Test
    void everyAlertIsPaged() {
        LeakAlerts service = serviceWith(new Reading("north", 5));

        List<Alert> alerts = service.alertsFor("north", List.of(new Elf("Pip", 3)));

        assertThat(paged).containsExactlyElementsOf(alerts);
    }

    @Test
    void countsTheElvesOnShiftsThreeAndFour() {
        LeakAlerts service = serviceWith();

        int coverage = service.nightCoverage(List.of(new Elf("Pip", 3), new Elf("Wren", 4), new Elf("Tilly", 1)));

        assertThat(coverage).isEqualTo(2);
    }

    @Test
    void pagesEachNightElfOnceForTheZoneWithTheLowestLevel() {
        LeakAlerts service = serviceWith(new Reading("north", 9), new Reading("north", 4));

        service.alertsFor("north", List.of(new Elf("Pip", 3)));

        assertThat(paged).hasSize(1);
        assertThat(paged.get(0).level()).isEqualTo(4);
    }

    @Test
    void readsTheSensorsOnceWhateverTheNumberOfElves() {
        AtomicInteger reads = new AtomicInteger();
        LeakAlerts service = new LeakAlerts(() -> {
            reads.incrementAndGet();
            return List.of(new Reading("north", 5));
        }, pager, "test-key", Clock.fixed(NOW, ZoneOffset.UTC));

        service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4), new Elf("Bo", 3)));

        assertThat(reads).hasValue(1);
    }

    @Test
    void stampsTheAlertWithTheClockTimeEvenWhenThePagerIsSlow() {
        Pager slowPager = (apiKey, alert) -> sleep(200);
        LeakAlerts service = serviceWith(slowPager, new Reading("north", 5));

        Alert alert = service.alertsFor("north", List.of(new Elf("Pip", 3))).get(0);

        assertThat(alert.at()).isEqualTo(NOW);
    }

    @Test
    void keepsPagingTheNightShiftWhenOnePagerFails() {
        Pager pipsPagerIsAtTheRepairShop = (apiKey, alert) -> {
            if (alert.elf().equals("Pip")) {
                throw new IllegalStateException("pager offline");
            }
            paged.add(alert);
        };
        LeakAlerts service = serviceWith(pipsPagerIsAtTheRepairShop, new Reading("north", 5));

        List<Alert> reported = service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4)));

        assertThat(paged).extracting(Alert::elf).containsExactly("Wren");
        assertThat(reported).extracting(Alert::elf).containsExactly("Wren");
    }

    @Test
    void leavesAGapBetweenPagesBecauseTheGatewayDropsFastMessages() {
        LeakAlerts service = serviceWith(new Reading("north", 5));

        service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4)));

        long gapMillis = (pagedAtNanos.get(1) - pagedAtNanos.get(0)) / 1_000_000;
        assertThat(gapMillis).isGreaterThanOrEqualTo(LeakAlerts.PAGER_GAP_MILLIS - 10);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
