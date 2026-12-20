package town.xmas.infrastructure.secondary;

import org.springframework.stereotype.Repository;
import town.xmas.application.ports.ZoneRepository;
import town.xmas.domain.WaterAllocation;
import town.xmas.domain.WaterZone;
import town.xmas.domain.ZonePriority;
import town.xmas.infrastructure.persistence.AllocationEntity;
import town.xmas.infrastructure.persistence.AllocationJpaRepository;
import town.xmas.infrastructure.persistence.ZoneJpaRepository;

import java.util.List;

@Repository
public class SqlZoneRepository implements ZoneRepository {
    private final ZoneJpaRepository zones;
    private final AllocationJpaRepository allocations;

    public SqlZoneRepository(
        ZoneJpaRepository zones,
        AllocationJpaRepository allocations
    ) {
        this.zones = zones;
        this.allocations = allocations;
    }

    @Override
    public List<WaterZone> listDemandingZones() {
        return zones.findByRequestedLitresGreaterThanOrderByPriorityDesc(0)
            .stream()
            .map(zone -> new WaterZone(
                zone.getId(),
                zone.getName(),
                zone.getRequestedLitres(),
                ZonePriority.fromValue(zone.getPriority())
            ))
            .toList();
    }

    @Override
    public void saveAllocations(List<WaterAllocation> allocationList) {
        allocations.saveAll(allocationList.stream()
            .map(allocation -> new AllocationEntity(
                allocation.zoneId(),
                allocation.zoneName(),
                allocation.litres(),
                allocation.priority().value()
            ))
            .toList());
    }
}
