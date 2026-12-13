import { Decimal } from "decimal.js";

export type AllocationResult = "approved" | "partial" | "rejected";

export interface CraftAllocationRequest {
    readonly elfName: string;
    readonly project: string;
    readonly requestedBudget: Decimal;
    readonly yearsOfService: number;
    readonly deliveredProjectsLastYear: number;
    readonly lateDeliveriesLastYear: number;
}

export interface AllocationDecision {
    readonly result: AllocationResult;
    readonly approvedBudget: Decimal;
    readonly reason: string;
}

export const AllocationDecision = {
    of: (result: AllocationResult, approvedBudget: Decimal, reason = ""): AllocationDecision => ({
        result,
        approvedBudget,
        reason,
    }),
    rejected: (reason = ""): AllocationDecision => AllocationDecision.of("rejected", new Decimal(0), reason),
    partial: (cap: Decimal): AllocationDecision => AllocationDecision.of("partial", cap, mediumRiskReason(cap)),
    approvedAtMediumRisk: (budget: Decimal, cap: Decimal): AllocationDecision =>
        AllocationDecision.of("approved", budget, mediumRiskReason(cap)),
};

const mediumRiskReason = (cap: Decimal): string => `Accepted but at medium risk, budget capped at ${cap}`;

type RiskLevel = "LOW" | "MEDIUM" | "HIGH";

const MAX_BUDGET_FOR_LOW_RISK = new Decimal(500);
const MAX_BUDGET_FOR_MEDIUM_RISK = new Decimal(200);
const MIN_DELIVERIES_FOR_GOOD_SCORE = 5;
const MAX_LATE_RATIO_FOR_GOOD_SCORE = 0.2;

export class CreditBureau {
    evaluate(request: CraftAllocationRequest): AllocationDecision {
        if (request.yearsOfService < 1) {
            return AllocationDecision.rejected("On probation: less than one year of service");
        }

        const performanceScore = calculatePerformanceScore(request);

        const riskLevel = computeRiskLevel(request, performanceScore);

        return makeDecision(request, riskLevel);
    }
}

function makeDecision(request: CraftAllocationRequest, riskLevel: RiskLevel): AllocationDecision {
    switch (riskLevel) {
        case "LOW":
            return AllocationDecision.of("approved", request.requestedBudget);
        case "MEDIUM":
            return request.requestedBudget.lte(MAX_BUDGET_FOR_MEDIUM_RISK)
                ? AllocationDecision.approvedAtMediumRisk(request.requestedBudget, MAX_BUDGET_FOR_MEDIUM_RISK)
                : AllocationDecision.partial(MAX_BUDGET_FOR_MEDIUM_RISK);
        default:
            return AllocationDecision.rejected();
    }
}

function computeRiskLevel(request: CraftAllocationRequest, performanceScore: number): RiskLevel {
    if (performanceScore >= 0.8 && request.requestedBudget.lte(MAX_BUDGET_FOR_LOW_RISK)) return "LOW";
    if (performanceScore >= 0.5) return "MEDIUM";
    return "HIGH";
}

function calculatePerformanceScore(request: CraftAllocationRequest): number {
    if (request.deliveredProjectsLastYear === 0) return 0;

    const lateRatio = request.lateDeliveriesLastYear / request.deliveredProjectsLastYear;
    const deliveryScore = request.deliveredProjectsLastYear >= MIN_DELIVERIES_FOR_GOOD_SCORE ? 1 : 0.5;
    const punctualityScore = lateRatio <= MAX_LATE_RATIO_FOR_GOOD_SCORE ? 1 : 0;
    const seniorityBonus = request.yearsOfService >= 10 ? 0.2 : 0;

    return (deliveryScore + punctualityScore) / 2 + seniorityBonus;
}
