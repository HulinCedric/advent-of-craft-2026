from fastapi import APIRouter

from town_xmas.application.distribution_request import DistributionRequest
from town_xmas.application.ports import DistributeWater
from town_xmas.api.schemas import AllocationResponse, DistributionPayload


def create_distribution_router(use_case: DistributeWater) -> APIRouter:
    router = APIRouter()

    @router.post("/distribution", response_model=list[AllocationResponse])
    def distribute(request: DistributionPayload) -> list[AllocationResponse]:
        allocations = use_case.execute(
            DistributionRequest(request.available_litres)
        )
        return [
            AllocationResponse(
                zoneId=allocation.zone_id,
                zoneName=allocation.zone_name,
                litres=allocation.litres,
                priority=allocation.priority.value,
            )
            for allocation in allocations
        ]

    return router
