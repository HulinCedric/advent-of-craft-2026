from dataclasses import dataclass
from decimal import Decimal
from enum import StrEnum


class AllocationResult(StrEnum):
    APPROVED = "approved"
    PARTIAL = "partial"
    REJECTED = "rejected"


@dataclass(frozen=True)
class CraftAllocationRequest:
    elf_name: str
    project: str
    requested_budget: Decimal
    years_of_service: int
    delivered_projects_last_year: int
    late_deliveries_last_year: int


@dataclass(frozen=True)
class AllocationDecision:
    result: AllocationResult
    approved_budget: Decimal


MAX_BUDGET_FOR_LOW_RISK = Decimal(500)
MAX_BUDGET_FOR_MEDIUM_RISK = Decimal(200)
MIN_DELIVERIES_FOR_GOOD_SCORE = 5
MAX_LATE_RATIO_FOR_GOOD_SCORE = 0.2


class CreditBureau:
    def evaluate(self, request: CraftAllocationRequest) -> AllocationDecision:
        if request.delivered_projects_last_year == 0:
            performance_score = 0.0
        else:
            late_ratio = request.late_deliveries_last_year / request.delivered_projects_last_year
            delivery_score = 1.0 if request.delivered_projects_last_year >= MIN_DELIVERIES_FOR_GOOD_SCORE else 0.5
            punctuality_score = 1.0 if late_ratio <= MAX_LATE_RATIO_FOR_GOOD_SCORE else 0.0
            seniority_bonus = 0.2 if request.years_of_service >= 10 else 0.0

            performance_score = (delivery_score + punctuality_score) / 2.0 + seniority_bonus

        if performance_score >= 0.8 and request.requested_budget <= MAX_BUDGET_FOR_LOW_RISK:
            risk_level = "LOW"
        else:
            if performance_score >= 0.5:
                risk_level = "MEDIUM"
            else:
                risk_level = "HIGH"

        match risk_level:
            case "LOW":
                return AllocationDecision(AllocationResult.APPROVED, request.requested_budget)
            case "MEDIUM":
                if request.requested_budget <= MAX_BUDGET_FOR_MEDIUM_RISK:
                    return AllocationDecision(AllocationResult.APPROVED, request.requested_budget)
                return AllocationDecision(AllocationResult.PARTIAL, MAX_BUDGET_FOR_MEDIUM_RISK)
            case _:
                return AllocationDecision(AllocationResult.REJECTED, Decimal(0))
