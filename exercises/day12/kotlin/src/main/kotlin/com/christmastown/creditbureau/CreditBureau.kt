package com.christmastown.creditbureau

import java.math.BigDecimal

enum class AllocationResult { APPROVED, PARTIAL, REJECTED }

data class CraftAllocationRequest(
    val elfName: String,
    val project: String,
    val requestedBudget: BigDecimal,
    val yearsOfService: Int,
    val deliveredProjectsLastYear: Int,
    val lateDeliveriesLastYear: Int,
)

data class AllocationDecision(val result: AllocationResult, val approvedBudget: BigDecimal)

class CreditBureau {
    fun evaluate(request: CraftAllocationRequest): AllocationDecision {
        var performanceScore: Double
        if (request.deliveredProjectsLastYear == 0) {
            performanceScore = 0.0
        } else {
            val lateRatio = request.lateDeliveriesLastYear.toDouble() / request.deliveredProjectsLastYear
            val deliveryScore = if (request.deliveredProjectsLastYear >= MIN_DELIVERIES_FOR_GOOD_SCORE) 1.0 else 0.5
            val punctualityScore = if (lateRatio <= MAX_LATE_RATIO_FOR_GOOD_SCORE) 1.0 else 0.0
            val seniorityBonus = if (request.yearsOfService >= 10) 0.2 else 0.0

            performanceScore = (deliveryScore + punctualityScore) / 2.0 + seniorityBonus
        }

        var riskLevel: String?
        if (performanceScore >= 0.8 && request.requestedBudget <= MAX_BUDGET_FOR_LOW_RISK) {
            riskLevel = "LOW"
        } else {
            if (performanceScore >= 0.5) {
                riskLevel = "MEDIUM"
            } else {
                riskLevel = "HIGH"
            }
        }

        return when (riskLevel) {
            "LOW" -> AllocationDecision(AllocationResult.APPROVED, request.requestedBudget)
            "MEDIUM" -> if (request.requestedBudget <= MAX_BUDGET_FOR_MEDIUM_RISK) {
                AllocationDecision(AllocationResult.APPROVED, request.requestedBudget)
            } else {
                AllocationDecision(AllocationResult.PARTIAL, MAX_BUDGET_FOR_MEDIUM_RISK)
            }
            else -> AllocationDecision(AllocationResult.REJECTED, BigDecimal.ZERO)
        }
    }

    private companion object {
        val MAX_BUDGET_FOR_LOW_RISK = 500.toBigDecimal()
        val MAX_BUDGET_FOR_MEDIUM_RISK = 200.toBigDecimal()
        const val MIN_DELIVERIES_FOR_GOOD_SCORE = 5
        const val MAX_LATE_RATIO_FOR_GOOD_SCORE = 0.2
    }
}
