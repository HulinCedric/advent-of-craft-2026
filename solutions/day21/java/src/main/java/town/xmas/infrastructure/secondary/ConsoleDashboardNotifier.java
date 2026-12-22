package town.xmas.infrastructure.secondary;

import org.springframework.stereotype.Component;
import town.xmas.application.ports.DashboardNotifier;
import town.xmas.dashboard.domain.AllocationNotificationPolicy;
import town.xmas.dashboard.domain.ZoneSupply;
import town.xmas.domain.WaterAllocation;

import java.util.List;

@Component
public class ConsoleDashboardNotifier implements DashboardNotifier {
    private final AllocationNotificationPolicy policy = new AllocationNotificationPolicy();

    @Override
    public void notifyDashboard(List<WaterAllocation> allocations) {
        var supplies = allocations.stream()
            .map(allocation -> new ZoneSupply(
                allocation.zoneName(),
                allocation.litres(),
                allocation.priority().toString()
            ))
            .toList();

        for (var notification : policy.forAllocations(supplies)) {
            System.out.println("Tableau de bord : " + notification.zone()
                + ", " + notification.litres() + " L (" + notification.priority() + ")");
        }
    }
}
