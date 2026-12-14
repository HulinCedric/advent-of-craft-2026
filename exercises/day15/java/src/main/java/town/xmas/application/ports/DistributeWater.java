package town.xmas.application.ports;

import town.xmas.application.DistributionRequest;
import town.xmas.domain.WaterAllocation;

import java.util.List;

public interface DistributeWater {
    List<WaterAllocation> execute(DistributionRequest request);
}
