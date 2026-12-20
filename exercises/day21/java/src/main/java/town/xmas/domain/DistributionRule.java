package town.xmas.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DistributionRule {
    private DistributionRule() {}

    public static List<WaterAllocation> plan(
        Iterable<WaterZone> zones,
        int availableLitres
    ) {
        int remainingLitres = availableLitres;
        List<WaterAllocation> allocations = new ArrayList<>();

        List<WaterZone> orderedZones = new ArrayList<>();
        zones.forEach(orderedZones::add);
        orderedZones.sort(Comparator.comparing(
            zone -> zone.priority().value(),
            Comparator.reverseOrder()
        ));

        for (WaterZone zone : orderedZones) {
            if (remainingLitres <= 0) {
                break;
            }

            int litres = Math.min(zone.requestedLitres(), remainingLitres);
            if (litres <= 0) {
                continue;
            }

            allocations.add(new WaterAllocation(
                zone.id(),
                zone.name(),
                litres,
                zone.priority()
            ));
            remainingLitres -= litres;
        }

        return List.copyOf(allocations);
    }
}
