package town.xmas.application.ports;

import town.xmas.domain.WaterAllocation;
import town.xmas.domain.WaterZone;

import java.util.List;

public interface ZoneRepository {
    List<WaterZone> listDemandingZones();
    void saveAllocations(List<WaterAllocation> allocations);
}
