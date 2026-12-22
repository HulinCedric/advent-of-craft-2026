package town.xmas;

import org.junit.jupiter.api.Test;
import town.xmas.domain.DistributionRule;
import town.xmas.domain.WaterZone;
import town.xmas.domain.ZonePriority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DistributionRuleTest {
    @Test
    void servesTheRepairWorkshopFirstWhateverTheZoneOrder() {
        var zones = List.of(
            new WaterZone("decorations", "Décorations", 40, ZonePriority.NonEssential),
            new WaterZone("network-repair", "Réparation", 20, ZonePriority.RepairWorkshop));
        var allocations = DistributionRule.plan(zones, 25);
        assertEquals(List.of("network-repair", "decorations"),
            allocations.stream().map(zone -> zone.zoneId()).toList());
        assertEquals(List.of(20, 5),
            allocations.stream().map(zone -> zone.litres()).toList());
    }

    @Test
    void stopsAllocatingWhenTheWaterRunsOut() {
        var zones = List.of(
            new WaterZone("network-repair", "Réparation", 20, ZonePriority.RepairWorkshop),
            new WaterZone("decorations", "Décorations", 40, ZonePriority.NonEssential));
        var allocations = DistributionRule.plan(zones, 20);
        assertEquals(1, allocations.size());
        assertEquals("network-repair", allocations.get(0).zoneId());
        assertEquals(20, allocations.get(0).litres());
    }
}
