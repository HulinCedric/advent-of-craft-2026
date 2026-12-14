package town.xmas.api

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import town.xmas.application.DistributionRequest
import town.xmas.application.ports.DistributeWater
import town.xmas.domain.WaterAllocation

@RestController
class DistributionEndpoint(
    private val useCase: DistributeWater,
) {
    @PostMapping("/distribution")
    fun distribute(@RequestBody request: DistributionRequest): List<WaterAllocation> =
        useCase.execute(request)
}
