package town.xmas.application.ports;

import town.xmas.domain.WaterAllocation;

import java.util.List;

public interface ValveController {
    void apply(List<WaterAllocation> allocations);
}
