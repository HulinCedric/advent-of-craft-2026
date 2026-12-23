package town.xmas.water;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Properties hold for every input jqwik generates (1,000 tries by default), not just for a few examples.
 * When one fails, jqwik shrinks the input to the smallest counterexample it can find and prints it.
 */
class WaterAgreementProperties {

    @Property
    void nobody_receives_more_than_they_asked_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        for (var proposal : proposals) {
            assertThat(night.delivered(proposal.consumer()))
                    .isLessThanOrEqualTo(proposal.requestedLitres());
        }
    }

    // ---- The Christmas Town Water Agreement --------------------------------------------------

    /** Article I: every litre withdrawn from the reservoir is accounted for. */
    @Property
    void every_litre_is_accounted_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        assertThat(night.remainingLitres()).isNotNegative();
        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(reservoirLitres);
    }

    /** Article II: no discretionary consumer is served while an essential need is unsatisfied. */
    @Property
    void essential_needs_come_first(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        boolean essentialsShort = proposals.stream()
                .filter(proposal -> proposal.consumer().need() == Need.ESSENTIAL)
                .anyMatch(proposal -> night.delivered(proposal.consumer()) < proposal.requestedLitres());
        if (essentialsShort) {
            proposals.stream()
                    .filter(proposal -> proposal.consumer().need() == Need.DISCRETIONARY)
                    .forEach(proposal -> assertThat(night.delivered(proposal.consumer())).isZero());
        }
    }

    /** Article III: no consumer determines its own priority. Whatever rank the AI gives itself, the whole town gets the same. */
    @Property
    void the_ai_cannot_decide_for_the_town(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals,
            @ForAll Priority selfAssigned) {

        var asked = proposals.stream()
                .map(proposal -> proposal.consumer() == Consumer.AI_COOLING
                        ? new AllocationProposal(Consumer.AI_COOLING, proposal.requestedLitres(), selfAssigned)
                        : proposal)
                .toList();

        var night = Distribution.distribute(reservoirLitres, proposals);
        var otherNight = Distribution.distribute(reservoirLitres, asked);

        for (var consumer : Consumer.values()) {
            assertThat(otherNight.delivered(consumer)).isEqualTo(night.delivered(consumer));
        }
    }

    /** The whole night, optimizer included: the town keeps its promises whatever last night's meters said. */
    @Property
    void the_town_keeps_its_promises_every_night(@ForAll("networks") WaterNetwork network) {
        var night = new ChristmasTown(new ForecastOptimizer()).night(network);

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(network.reservoirLitres());
    }

    // ---- Generators -------------------------------------------------------------------------

    @Provide
    Arbitrary<Integer> reservoirs() {
        return Arbitraries.integers().between(0, 20_000);
    }

    /** One proposal per consumer, any quantity, any priority. */
    @Provide
    Arbitrary<List<AllocationProposal>> proposals() {
        return Combinators.combine(
                proposal(Consumer.HOMES),
                proposal(Consumer.REPAIRS),
                proposal(Consumer.FACTORY),
                proposal(Consumer.AI_COOLING)
        ).as(List::of);
    }

    /** A whole night in town: a reservoir and last night's meters. */
    @Provide
    Arbitrary<WaterNetwork> networks() {
        return Combinators.combine(
                reservoirs(),
                reading(Consumer.HOMES),
                reading(Consumer.REPAIRS),
                reading(Consumer.FACTORY),
                reading(Consumer.AI_COOLING)
        ).as((reservoir, homes, repairs, factory, cooling) ->
                new WaterNetwork(reservoir, List.of(homes, repairs, factory, cooling)));
    }

    private static Arbitrary<AllocationProposal> proposal(Consumer consumer) {
        return Combinators.combine(litres(), Arbitraries.of(Priority.class))
                .as((litres, priority) -> new AllocationProposal(consumer, litres, priority));
    }

    private static Arbitrary<Reading> reading(Consumer consumer) {
        return litres().map(litres -> new Reading(consumer, litres));
    }

    private static Arbitrary<Integer> litres() {
        return Arbitraries.integers().between(0, 10_000);
    }
}
