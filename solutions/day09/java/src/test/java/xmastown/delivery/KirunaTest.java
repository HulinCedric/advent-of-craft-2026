package xmastown.delivery;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static xmastown.delivery.DestinationBuilder.aDestination;

class KirunaTest {

    @Test
    void loads_a_sleigh_for_a_parcel_to_kiruna_at_exactly_500_km() {
        var ledger = new DeliveryLedger(LocalDate.of(2026, 12, 24));
        var planner = new DeliveryPlanner(ledger);

        planner.chooseDeliveryMethod(new Gift("G042", "Wooden train", 1200, false), new Destination("Kiruna", 500, false, false));

        assertThat(ledger.lines()).isEqualTo(List.of("2026-12-24;G042;SLG", "2026-12-24;G042;TRK_MAGIC"));
    }

    @Test
    void destination_isNear_keeps_the_workshop_map_limit() {
        assertThat(new Destination("Kiruna", 500, false, false).isNear()).isFalse();
    }

    @Test
    void kiruna_is_near_for_deliveries() {
        assertThat(aDestination().at(500).build().isNearForDeliveries()).isTrue();
    }
}
