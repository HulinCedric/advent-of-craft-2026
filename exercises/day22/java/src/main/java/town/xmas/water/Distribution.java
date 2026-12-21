package town.xmas.water;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class Distribution {

    private Distribution() {
    }

    public static NightResult distribute(int reservoirLitres, List<AllocationProposal> proposals) {
        Map<Priority, List<AllocationProposal>> tiers = new TreeMap<>(Comparator.naturalOrder());
        proposals.stream()
                .sorted(Comparator.comparing(AllocationProposal::priority))
                .forEach(proposal -> tiers.computeIfAbsent(proposal.priority(), p -> new ArrayList<>()).add(proposal));

        var deliveries = new EnumMap<Consumer, Integer>(Consumer.class);
        int remaining = reservoirLitres;

        for (var tier : tiers.values()) {
            int tierDemand = tier.stream().mapToInt(AllocationProposal::requestedLitres).sum();
            if (tierDemand <= remaining) {
                tier.forEach(proposal -> deliveries.put(proposal.consumer(), proposal.requestedLitres()));
                remaining -= tierDemand;
            } else {
                // Not enough for this tier: share what is left fairly, in proportion to each request.
                for (var proposal : tier) {
                    int share = (int) Math.round((double) remaining * proposal.requestedLitres() / tierDemand);
                    deliveries.put(proposal.consumer(), share);
                }
                remaining = 0;
            }
        }

        return new NightResult(deliveries, remaining);
    }
}
