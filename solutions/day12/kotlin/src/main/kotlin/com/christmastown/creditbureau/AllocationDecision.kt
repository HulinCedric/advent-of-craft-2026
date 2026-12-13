package com.christmastown.creditbureau

import java.math.BigDecimal

data class AllocationDecision(
    val result: AllocationResult,
    val approvedBudget: BigDecimal,
    val reason: String = "",
) {
    companion object {
        fun rejected(reason: String = "") = AllocationDecision(AllocationResult.REJECTED, BigDecimal.ZERO, reason)

        fun partial(cap: BigDecimal) = AllocationDecision(AllocationResult.PARTIAL, cap, mediumRiskReason(cap))

        fun approvedAtMediumRisk(budget: BigDecimal, cap: BigDecimal) =
            AllocationDecision(AllocationResult.APPROVED, budget, mediumRiskReason(cap))

        private fun mediumRiskReason(cap: BigDecimal) = "Accepted but at medium risk, budget capped at $cap"
    }
}
