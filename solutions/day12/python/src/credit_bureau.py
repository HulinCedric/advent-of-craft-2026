from __future__ import annotations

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
    reason: str = ""

    @classmethod
    def rejected(cls, reason: str = "") -> AllocationDecision:
        return cls(AllocationResult.REJECTED, Decimal(0), reason)

    @classmethod
    def partial(cls, cap: Decimal) -> AllocationDecision:
        return cls(AllocationResult.PARTIAL, cap, _medium_risk_reason(cap))

    @classmethod
    def approved_at_medium_risk(cls, budget: Decimal, cap: Decimal) -> AllocationDecision:
        return cls(AllocationResult.APPROVED, budget, _medium_risk_reason(cap))


def _medium_risk_reason(cap: Decimal) -> str:
    return f"Accepted but at medium risk, budget capped at {cap}"


MAX_BUDGET_FOR_LOW_RISK = Decimal(500)
MAX_BUDGET_FOR_MEDIUM_RISK = Decimal(200)
MIN_DELIVERIES_FOR_GOOD_SCORE = 5
MAX_LATE_RATIO_FOR_GOOD_SCORE = 0.2


class CreditBureau:
    def evaluate(self, request: CraftAllocationRequest) -> AllocationDecision:
        if request.years_of_service < 1:
            return AllocationDecision.rejected("On probation: less than one year of service")

        performance_score = _calculate_performance_score(request)

        risk_level = _compute_risk_level(request, performance_score)

        return _make_decision(request, risk_level)


def _make_decision(request: CraftAllocationRequest, risk_level: str) -> AllocationDecision:
    match risk_level:
        case "LOW":
            return AllocationDecision(AllocationResult.APPROVED, request.requested_budget)
        case "MEDIUM" if request.requested_budget <= MAX_BUDGET_FOR_MEDIUM_RISK:
            return AllocationDecision.approved_at_medium_risk(request.requested_budget, MAX_BUDGET_FOR_MEDIUM_RISK)
        case "MEDIUM":
            return AllocationDecision.partial(MAX_BUDGET_FOR_MEDIUM_RISK)
        case _:
            return AllocationDecision.rejected()


def _compute_risk_level(request: CraftAllocationRequest, performance_score: float) -> str:
    if performance_score >= 0.8 and request.requested_budget <= MAX_BUDGET_FOR_LOW_RISK:
        return "LOW"
    if performance_score >= 0.5:
        return "MEDIUM"
    return "HIGH"


def _calculate_performance_score(request: CraftAllocationRequest) -> float:
    if request.delivered_projects_last_year == 0:
        return 0.0

    late_ratio = request.late_deliveries_last_year / request.delivered_projects_last_year
    delivery_score = 1.0 if request.delivered_projects_last_year >= MIN_DELIVERIES_FOR_GOOD_SCORE else 0.5
    punctuality_score = 1.0 if late_ratio <= MAX_LATE_RATIO_FOR_GOOD_SCORE else 0.0
    seniority_bonus = 0.2 if request.years_of_service >= 10 else 0.0

    return (delivery_score + punctuality_score) / 2.0 + seniority_bonus
