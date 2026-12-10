package xmastown.delivery;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static xmastown.delivery.DestinationBuilder.aDestination;
import static xmastown.delivery.GiftBuilder.aDigitalGift;
import static xmastown.delivery.GiftBuilder.aParcel;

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
        var parcel = aParcel().weighing(1200).build();

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"));
    }

    @Test
    void sends_a_gift_across_the_ocean_by_magic_sleigh() {
        planner.chooseDeliveryMethod(new Gift("G003", "Kite", 900, false), new Destination("Montréal", 4200, false, true));

        assertThat(ledger.findLastCode("G003")).isNotNull();
        assertThat(ledger.lines()).contains("2026-12-24;G003;SLG_MAGIC");
    }

    @Test
    void flies_a_parcel_under_1_kg_to_a_near_city_by_drone() {
        var parcel = aParcel().weighing(600).build();

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"));
    }

    @Test
    void flies_a_parcel_of_999_g_to_kiruna_at_exactly_500_km() {
        var parcel = aParcel().weighing(999).build();

        planner.chooseDeliveryMethod(parcel, aDestination().at(500).build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"));
    }

    @Test
    void flies_a_parcel_of_0_g_by_drone() {
        var parcel = aParcel().weighing(0).build();

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"));
    }

    @Test
    void keeps_the_classic_sleigh_for_a_parcel_of_exactly_1_kg() {
        var parcel = aParcel().weighing(1000).build();

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"));
    }

    @Test
    void does_not_fly_a_digital_gift() {
        var gift = aDigitalGift().weighing(600).build();

        planner.chooseDeliveryMethod(gift, aDestination().at(120).build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(gift, "EML", "SLG", "TRK_MAGIC"));
    }

    @Test
    void does_not_fly_a_parcel_to_a_destination_that_is_not_near() {
        var parcel = aParcel().weighing(600).build();

        planner.chooseDeliveryMethod(parcel, aDestination().at(501).build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(parcel, "TRK_MAGIC"));
    }

    @Test
    void flies_a_parcel_across_the_sea_and_adds_the_magic_sleigh() {
        var parcel = aParcel().weighing(600).build();

        planner.chooseDeliveryMethod(parcel, aDestination().at(400).acrossTheSea().build());

        assertThat(ledger.lines()).isEqualTo(ledgerLinesOf(parcel, "DRN", "SLG_MAGIC", "TRK_MAGIC"));
    }

    private static List<String> ledgerLinesOf(Gift gift, String... codes) {
        return Arrays.stream(codes).map(code -> "2026-12-24;" + gift.id() + ";" + code).toList();
    }
}
