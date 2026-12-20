package town.xmas;

import org.junit.jupiter.api.Test;
import town.xmas.domain.WaterAllocation;
import town.xmas.domain.ZonePriority;
import town.xmas.infrastructure.secondary.ConsoleDashboardNotifier;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleDashboardNotifierTest {
    @Test
    void writesOneNotificationPerAllocationWithItsPriority() {
        var originalOut = System.out;
        var output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));
            new ConsoleDashboardNotifier().notifyDashboard(List.of(
                new WaterAllocation("kitchen", "Cuisine", 15, ZonePriority.NonEssential),
                new WaterAllocation("network-repair", "Réparation", 5, ZonePriority.RepairWorkshop)));
        } finally {
            System.setOut(originalOut);
        }
        assertEquals(
            "Tableau de bord : Cuisine, 15 L (NonEssential)" + System.lineSeparator()
                + "Tableau de bord : Réparation, 5 L (RepairWorkshop)" + System.lineSeparator(),
            output.toString());
    }
}
