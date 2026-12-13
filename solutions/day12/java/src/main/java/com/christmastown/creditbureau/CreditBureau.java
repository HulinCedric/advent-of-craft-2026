package com.christmastown.creditbureau;

import java.math.BigDecimal;

public class CreditBureau {
    private static final BigDecimal MAX_BUDGET_FOR_LOW_RISK = BigDecimal.valueOf(500);
    private static final BigDecimal MAX_BUDGET_FOR_MEDIUM_RISK = BigDecimal.valueOf(200);
    private static final int MIN_DELIVERIES_FOR_GOOD_SCORE = 5;
    private static final double MAX_LATE_RATIO_FOR_GOOD_SCORE = 0.2;

    public AllocationDecision evaluate(CraftAllocationRequest request) {
        if (request.yearsOfService() < 1) {
            return AllocationDecision.rejected("On probation: less than one year of service");
        }

        var performanceScore = calculatePerformanceScore(request);

        var riskLevel = computeRiskLevel(request, performanceScore);

        return makeDecision(request, riskLevel);
    }

    private static AllocationDecision makeDecision(CraftAllocationRequest request, String riskLevel) {
        return switch (riskLevel) {
            case "LOW" -> new AllocationDecision(AllocationResult.APPROVED, request.requestedBudget());
            case "MEDIUM" -> request.requestedBudget().compareTo(MAX_BUDGET_FOR_MEDIUM_RISK) <= 0
                ? AllocationDecision.approvedAtMediumRisk(request.requestedBudget(), MAX_BUDGET_FOR_MEDIUM_RISK)
                : AllocationDecision.partial(MAX_BUDGET_FOR_MEDIUM_RISK);
            default -> AllocationDecision.rejected();
        };
    }

    private static String computeRiskLevel(CraftAllocationRequest request, double performanceScore) {
        if (performanceScore >= 0.8 && request.requestedBudget().compareTo(MAX_BUDGET_FOR_LOW_RISK) <= 0) {
            return "LOW";
        }
        if (performanceScore >= 0.5) {
            return "MEDIUM";
        }
        return "HIGH";
    }

    private static double calculatePerformanceScore(CraftAllocationRequest request) {
        if (request.deliveredProjectsLastYear() == 0) {
            return 0.0;
        }

        var lateRatio = (double) request.lateDeliveriesLastYear() / request.deliveredProjectsLastYear();
        var deliveryScore = request.deliveredProjectsLastYear() >= MIN_DELIVERIES_FOR_GOOD_SCORE ? 1.0 : 0.5;
        var punctualityScore = lateRatio <= MAX_LATE_RATIO_FOR_GOOD_SCORE ? 1.0 : 0.0;
        var seniorityBonus = request.yearsOfService() >= 10 ? 0.2 : 0.0;

        return (deliveryScore + punctualityScore) / 2.0 + seniorityBonus;
    }
}
