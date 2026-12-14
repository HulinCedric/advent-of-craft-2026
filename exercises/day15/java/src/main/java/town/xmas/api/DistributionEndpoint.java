package town.xmas.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import town.xmas.application.DistributionRequest;
import town.xmas.application.ports.DistributeWater;
import town.xmas.domain.WaterAllocation;

import java.util.List;

@RestController
public class DistributionEndpoint {
    private final DistributeWater useCase;

    public DistributionEndpoint(DistributeWater useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/distribution")
    public ResponseEntity<List<WaterAllocation>> distribute(
        @RequestBody DistributionRequest request
    ) {
        return ResponseEntity.ok(useCase.execute(request));
    }
}
