package town.xmas.water;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public final class Distribution {

    private static final List<Need> SERVING_ORDER = List.of(Need.ESSENTIAL, Need.DISCRETIONARY);

    private Distribution() {
    }

    public static NightResult distribute(int reservoirLitres, List<AllocationProposal> proposals) {
        var deliveries = new EnumMap<Consumer, Integer>(Consumer.class);
        int remaining = reservoirLitres;

        for (var need : SERVING_ORDER) {
            var tier = tierOf(need, proposals);
            boolean shortTier = demandOf(tier) > remaining;
            var served = serve(tier, remaining);
            deliveries.putAll(served);
            remaining -= totalOf(served);
            if (shortTier) {
                break;
            }
        }

        return new NightResult(deliveries, remaining);
    }

    private static List<AllocationProposal> tierOf(Need need, List<AllocationProposal> proposals) {
        return proposals.stream()
                .filter(proposal -> proposal.consumer().need() == need)
                .toList();
    }

    private static long demandOf(List<AllocationProposal> tier) {
        return tier.stream().mapToLong(AllocationProposal::requestedLitres).sum();
    }

    private static Map<Consumer, Integer> serve(List<AllocationProposal> tier, int available) {
        long demand = demandOf(tier);
        return tier.stream().collect(toMap(
                AllocationProposal::consumer,
                proposal -> demand <= available
                        ? proposal.requestedLitres()
                        : shareRoundedDown(available, proposal.requestedLitres(), demand)));
    }

    private static int totalOf(Map<Consumer, Integer> served) {
        return served.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static int shareRoundedDown(int available, int requested, long demand) {
        return (int) (available * (long) requested / demand);
    }
}
