package town.xmas.dashboard.domain;

import town.xmas.domain.WaterAllocation;

import java.util.List;

public final class AllocationNotificationPolicy {
    public List<Notification> forAllocations(List<WaterAllocation> allocations) {
        return allocations.stream()
            .map(allocation -> new Notification(
                allocation.zoneName(),
                allocation.litres(),
                allocation.priority().toString()
            ))
            .toList();
    }

    public record Notification(String zone, int litres, String priority) {}
}
