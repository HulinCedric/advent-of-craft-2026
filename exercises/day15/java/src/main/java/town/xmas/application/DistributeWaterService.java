package town.xmas.application;

import org.springframework.stereotype.Service;
import town.xmas.application.ports.DashboardNotifier;
import town.xmas.application.ports.DistributeWater;
import town.xmas.application.ports.ValveController;
import town.xmas.application.ports.ZoneRepository;
import town.xmas.domain.DistributionRule;
import town.xmas.domain.WaterAllocation;

import java.util.List;

@Service
public class DistributeWaterService implements DistributeWater {
    private final ZoneRepository zones;
    private final ValveController valves;
    private final DashboardNotifier dashboard;

    public DistributeWaterService(
        ZoneRepository zones,
        ValveController valves,
        DashboardNotifier dashboard
    ) {
        this.zones = zones;
        this.valves = valves;
        this.dashboard = dashboard;
    }

    @Override
    public List<WaterAllocation> execute(DistributionRequest request) {
        var candidates = zones.listDemandingZones();
        var allocations = DistributionRule.plan(candidates, request.availableLitres());

        zones.saveAllocations(allocations);
        valves.apply(allocations);
        dashboard.notifyDashboard(allocations);
        return allocations;
    }
}
