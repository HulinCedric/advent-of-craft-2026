package town.xmas.water;

import java.util.List;

public interface Optimizer {
    List<AllocationProposal> recommend(WaterNetwork network);
}
