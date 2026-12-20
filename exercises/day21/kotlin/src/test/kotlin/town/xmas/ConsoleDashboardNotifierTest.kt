package town.xmas

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.Test
import kotlin.test.assertEquals
import town.xmas.domain.WaterAllocation
import town.xmas.domain.ZonePriority
import town.xmas.infrastructure.secondary.dashboard.ConsoleDashboardNotifier

class ConsoleDashboardNotifierTest {
    @Test
    fun writesOneNotificationPerAllocationWithItsPriority() {
        val originalOut = System.out
        val output = ByteArrayOutputStream()
        try {
            System.setOut(PrintStream(output))
            ConsoleDashboardNotifier().notifyDashboard(
                listOf(
                    WaterAllocation("kitchen", "Cuisine", 15, ZonePriority.NonEssential),
                    WaterAllocation("network-repair", "Réparation", 5, ZonePriority.RepairWorkshop),
                ),
            )
        } finally {
            System.setOut(originalOut)
        }

        assertEquals(
            "Tableau de bord : Cuisine, 15 L (NonEssential)" + System.lineSeparator() +
                "Tableau de bord : Réparation, 5 L (RepairWorkshop)" + System.lineSeparator(),
            output.toString(),
        )
    }
}
