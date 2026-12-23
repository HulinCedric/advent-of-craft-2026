package town.xmas.water;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DistributionTest {

    @Test
    void everyone_is_served_when_the_reservoir_is_full() {
        var night = Distribution.distribute(10_000, List.of(
                new AllocationProposal(Consumer.HOMES, 1_200, Priority.HIGH),
                new AllocationProposal(Consumer.REPAIRS, 500, Priority.NORMAL),
                new AllocationProposal(Consumer.FACTORY, 1_300, Priority.NORMAL)));

        assertThat(night.delivered(Consumer.HOMES)).isEqualTo(1_200);
        assertThat(night.delivered(Consumer.REPAIRS)).isEqualTo(500);
        assertThat(night.delivered(Consumer.FACTORY)).isEqualTo(1_300);
        assertThat(night.remainingLitres()).isEqualTo(7_000);
    }

    @Test
    void higher_priority_is_served_first() {
        var night = Distribution.distribute(4_000, List.of(
                new AllocationProposal(Consumer.FACTORY, 3_000, Priority.LOW),
                new AllocationProposal(Consumer.HOMES, 3_000, Priority.CRITICAL)));

        assertThat(night.delivered(Consumer.HOMES)).isEqualTo(3_000);
        assertThat(night.delivered(Consumer.FACTORY)).isEqualTo(1_000);
    }

    @Test
    void a_shortage_is_shared_in_proportion_to_the_requests() {
        var night = Distribution.distribute(3_000, List.of(
                new AllocationProposal(Consumer.HOMES, 2_000, Priority.NORMAL),
                new AllocationProposal(Consumer.REPAIRS, 4_000, Priority.NORMAL)));

        assertThat(night.delivered(Consumer.HOMES)).isEqualTo(1_000);
        assertThat(night.delivered(Consumer.REPAIRS)).isEqualTo(2_000);
        assertThat(night.remainingLitres()).isZero();
    }

    @Test
    void a_litre_that_cannot_be_split_stays_in_the_reservoir() {
        var night = Distribution.distribute(1, List.of(
                new AllocationProposal(Consumer.HOMES, 2, Priority.CRITICAL),
                new AllocationProposal(Consumer.REPAIRS, 2, Priority.CRITICAL)));

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(1);
    }

    @Test
    void homes_get_a_margin_on_cold_nights() {
        var town = new ChristmasTown(new ForecastOptimizer());

        var night = town.night(new WaterNetwork(20_000, List.of(
                new Reading(Consumer.HOMES, 1_000),
                new Reading(Consumer.REPAIRS, 400))));

        assertThat(night.delivered(Consumer.HOMES)).isEqualTo(1_100);
        assertThat(night.delivered(Consumer.REPAIRS)).isEqualTo(400);
    }
}
