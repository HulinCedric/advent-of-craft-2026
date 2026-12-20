package town.xmas.application.ports;

import town.xmas.domain.WaterAllocation;

import java.util.List;

public interface DashboardNotifier {
    void notifyDashboard(List<WaterAllocation> allocations);
}
