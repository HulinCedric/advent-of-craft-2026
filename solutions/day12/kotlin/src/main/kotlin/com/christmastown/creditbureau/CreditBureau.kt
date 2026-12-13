package com.christmastown.creditbureau

import java.math.BigDecimal

enum class AllocationResult { APPROVED, PARTIAL, REJECTED }

class CreditBureau {
    fun evaluate(request: CraftAllocationRequest): AllocationDecision {
        if (request.yearsOfService < 1) {
            return AllocationDecision.rejected("On probation: less than one year of service")
        }

        val performanceScore = calculatePerformanceScore(request)

        val riskLevel = computeRiskLevel(request, performanceScore)

        return makeDecision(request, riskLevel)
    }

    private fun makeDecision(request: CraftAllocationRequest, riskLevel: String): AllocationDecision =
        when (riskLevel) {
            "LOW" -> AllocationDecision(AllocationResult.APPROVED, request.requestedBudget)
            "MEDIUM" -> if (request.requestedBudget <= MAX_BUDGET_FOR_MEDIUM_RISK) {
                AllocationDecision.approvedAtMediumRisk(request.requestedBudget, MAX_BUDGET_FOR_MEDIUM_RISK)
            } else {
                AllocationDecision.partial(MAX_BUDGET_FOR_MEDIUM_RISK)
            }
            else -> AllocationDecision.rejected()
        }

    private fun computeRiskLevel(request: CraftAllocationRequest, performanceScore: Double): String =
        when {
            performanceScore >= 0.8 && request.requestedBudget <= MAX_BUDGET_FOR_LOW_RISK -> "LOW"
            performanceScore >= 0.5 -> "MEDIUM"
            else -> "HIGH"
        }

    private fun calculatePerformanceScore(request: CraftAllocationRequest): Double {
        if (request.deliveredProjectsLastYear == 0) return 0.0

        val lateRatio = request.lateDeliveriesLastYear.toDouble() / request.deliveredProjectsLastYear
        val deliveryScore = if (request.deliveredProjectsLastYear >= MIN_DELIVERIES_FOR_GOOD_SCORE) 1.0 else 0.5
        val punctualityScore = if (lateRatio <= MAX_LATE_RATIO_FOR_GOOD_SCORE) 1.0 else 0.0
        val seniorityBonus = if (request.yearsOfService >= 10) 0.2 else 0.0

        return (deliveryScore + punctualityScore) / 2.0 + seniorityBonus
    }

    private companion object {
        val MAX_BUDGET_FOR_LOW_RISK: BigDecimal = 500.toBigDecimal()
        val MAX_BUDGET_FOR_MEDIUM_RISK: BigDecimal = 200.toBigDecimal()
        const val MIN_DELIVERIES_FOR_GOOD_SCORE = 5
        const val MAX_LATE_RATIO_FOR_GOOD_SCORE = 0.2
    }
}
