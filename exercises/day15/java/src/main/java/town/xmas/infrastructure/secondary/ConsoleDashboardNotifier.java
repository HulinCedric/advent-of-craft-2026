package town.xmas.infrastructure.secondary;

import org.springframework.stereotype.Component;
import town.xmas.application.ports.DashboardNotifier;
import town.xmas.domain.WaterAllocation;

import java.util.List;

@Component
public class ConsoleDashboardNotifier implements DashboardNotifier {
    @Override
    public void notifyDashboard(List<WaterAllocation> allocations) {
        System.out.println("Tableau de bord mis à jour : "
            + allocations.size() + " zones alimentées.");
    }
}
