package xmastown.delivery;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class DeliveryPlannerTest {

    private DeliveryLedger ledger;
    private DeliveryPlanner planner;

    @BeforeEach
    void setUp() {
        ledger = new DeliveryLedger(LocalDate.of(2026, 12, 24));
        planner = new DeliveryPlanner(ledger);
    }

    @Test
    void sends_a_digital_gift_by_email() {
        planner.chooseDeliveryMethod(new Gift("G001", "E-book", 0, true), new Destination("Paris", 2400, false, false));

        assertThat(ledger.lines()).contains("2026-12-24;G001;EML");
    }

    @Test
    void sends_a_light_gift_to_a_near_city_by_classic_sleigh() {
        planner.chooseDeliveryMethod(new Gift("G002", "Teddy bear", 600, false), new Destination("Rovaniemi", 120, false, false));

        assertThat(ledger.lines()).contains("2026-12-24;G002;SLG");
    }

    @Test
    void sends_a_gift_across_the_ocean_by_magic_sleigh() {
        planner.chooseDeliveryMethod(new Gift("G003", "Kite", 900, false), new Destination("Montréal", 4200, false, true));

        assertThat(ledger.findLastCode("G003")).isNotNull();
        assertThat(ledger.lines()).contains("2026-12-24;G003;SLG_MAGIC");
    }
}
