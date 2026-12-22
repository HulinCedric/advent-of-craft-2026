package town.xmas

import kotlin.test.Test
import kotlin.test.assertEquals
import town.xmas.domain.DistributionRule
import town.xmas.domain.WaterZone
import town.xmas.domain.ZonePriority

class DistributionRuleTest {
    @Test
    fun servesTheRepairWorkshopFirstWhateverTheZoneOrder() {
        val zones = listOf(
            WaterZone("decorations", "Décorations", 40, ZonePriority.NonEssential),
            WaterZone("network-repair", "Réparation", 20, ZonePriority.RepairWorkshop),
        )

        val allocations = DistributionRule.plan(zones, 25)

        assertEquals(listOf("network-repair", "decorations"), allocations.map { it.zoneId })
        assertEquals(listOf(20, 5), allocations.map { it.litres })
    }

    @Test
    fun stopsAllocatingWhenTheWaterRunsOut() {
        val zones = listOf(
            WaterZone("network-repair", "Réparation", 20, ZonePriority.RepairWorkshop),
            WaterZone("decorations", "Décorations", 40, ZonePriority.NonEssential),
        )

        val allocations = DistributionRule.plan(zones, 20)

        assertEquals(1, allocations.size)
        assertEquals("network-repair", allocations[0].zoneId)
        assertEquals(20, allocations[0].litres)
    }
}
