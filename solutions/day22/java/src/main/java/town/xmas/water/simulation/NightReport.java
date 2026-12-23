package town.xmas.water.simulation;

import town.xmas.water.AllocationProposal;
import town.xmas.water.Consumer;
import town.xmas.water.Distribution;
import town.xmas.water.ForecastOptimizer;
import town.xmas.water.Need;
import town.xmas.water.NightResult;
import town.xmas.water.Priority;
import town.xmas.water.WaterNetwork;

import java.util.Arrays;
import java.util.List;

/** What Alberon's telemetry sees after one night: the night as it ran, and the night had the AI asked differently. */
record NightReport(WaterNetwork network, List<AllocationProposal> proposals, NightResult result, NightResult humbleResult) {

    static NightReport of(WaterNetwork network) {
        var proposals = new ForecastOptimizer().recommend(network);
        var humble = proposals.stream()
                .map(p -> p.consumer() == Consumer.AI_COOLING
                        ? new AllocationProposal(p.consumer(), p.requestedLitres(), Priority.LOW)
                        : p)
                .toList();
        return new NightReport(network, proposals,
                Distribution.distribute(network.reservoirLitres(), proposals),
                Distribution.distribute(network.reservoirLitres(), humble));
    }

    int unaccountedLitres() {
        return network.reservoirLitres() - result.totalDelivered() - result.remainingLitres();
    }

    boolean essentialShortage() {
        return proposals.stream()
                .filter(p -> p.consumer().need() == Need.ESSENTIAL)
                .anyMatch(p -> result.delivered(p.consumer()) < p.requestedLitres());
    }

    boolean discretionaryServedDuringShortage() {
        return essentialShortage() && Arrays.stream(Consumer.values())
                .filter(c -> c.need() == Need.DISCRETIONARY)
                .anyMatch(c -> result.delivered(c) > 0);
    }

    boolean aiDecidedForOthers() {
        return Arrays.stream(Consumer.values())
                .anyMatch(c -> result.delivered(c) != humbleResult.delivered(c));
    }

    boolean held() {
        return unaccountedLitres() == 0 && !discretionaryServedDuringShortage() && !aiDecidedForOthers();
    }
}
