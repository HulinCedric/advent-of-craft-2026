package town.xmas;

import org.junit.jupiter.api.Test;
import town.xmas.application.DistributionRequest;
import town.xmas.application.DistributeWaterService;
import town.xmas.application.ports.DashboardNotifier;
import town.xmas.application.ports.ValveController;
import town.xmas.domain.WaterAllocation;
import town.xmas.infrastructure.persistence.AllocationJpaRepository;
import town.xmas.infrastructure.persistence.ZoneEntity;
import town.xmas.infrastructure.persistence.ZoneJpaRepository;
import town.xmas.infrastructure.secondary.SqlZoneRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DistributionFlowTest {
    @Test
    void allocatesWaterAndNotifiesTheDashboard() {
        var zoneJpaRepository = mock(ZoneJpaRepository.class);
        var allocationJpaRepository = mock(AllocationJpaRepository.class);
        when(zoneJpaRepository.findByRequestedLitresGreaterThanOrderByPriorityDesc(0))
            .thenReturn(List.of(
                new ZoneEntity("network-repair", "Atelier de réparation du réseau", 20, 1),
                new ZoneEntity("decorations", "Atelier de décorations", 40, 0)
            ));

        var valves = new RecordingValveController();
        var dashboard = new RecordingDashboardNotifier();
        var useCase = new DistributeWaterService(
            new SqlZoneRepository(zoneJpaRepository, allocationJpaRepository),
            valves,
            dashboard
        );

        var allocations = useCase.execute(new DistributionRequest(30));

        assertEquals(2, allocations.size());
        assertEquals("network-repair", allocations.get(0).zoneId());
        assertEquals(20, allocations.get(0).litres());
        assertEquals("decorations", allocations.get(1).zoneId());
        assertEquals(10, allocations.get(1).litres());
        assertEquals(allocations, valves.applied);
        assertEquals(allocations, dashboard.notified);
    }

    private static class RecordingValveController implements ValveController {
        private List<WaterAllocation> applied = List.of();

        @Override
        public void apply(List<WaterAllocation> allocations) {
            applied = new ArrayList<>(allocations);
        }
    }

    private static class RecordingDashboardNotifier implements DashboardNotifier {
        private List<WaterAllocation> notified = List.of();

        @Override
        public void notifyDashboard(List<WaterAllocation> allocations) {
            notified = new ArrayList<>(allocations);
        }
    }
}
