package town.xmas.dashboard.domain;

import java.util.List;

public final class AllocationNotificationPolicy {
    public List<Notification> forAllocations(List<ZoneSupply> allocations) {
        return allocations.stream()
            .map(allocation -> new Notification(
                allocation.zone(),
                allocation.litres(),
                allocation.priority().toString()
            ))
            .toList();
    }

    public record Notification(String zone, int litres, String priority) {}
}
