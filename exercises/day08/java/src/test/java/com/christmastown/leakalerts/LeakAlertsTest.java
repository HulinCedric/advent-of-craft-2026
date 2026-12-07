package com.christmastown.leakalerts;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class LeakAlertsTest {

    private final List<Alert> paged = new ArrayList<>();
    private final Pager pager = (apiKey, alert) -> paged.add(alert);

    private LeakAlerts serviceWith(Reading... readings) {
        return new LeakAlerts(() -> List.of(readings), pager);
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
    void stampsTheAlertWithTheCurrentTime() {
        LeakAlerts service = serviceWith(new Reading("north", 5));

        Alert alert = service.alertsFor("north", List.of(new Elf("Pip", 3))).get(0);

        assertThat(alert.at()).isCloseTo(Instant.now(), within(350, ChronoUnit.MILLIS));
    }
}
