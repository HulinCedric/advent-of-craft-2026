package christmastown.creditbureau

case class AllocationDecision(result: AllocationResult, approvedBudget: BigDecimal, reason: String = "")

object AllocationDecision:
  def rejected(reason: String = ""): AllocationDecision =
    AllocationDecision(AllocationResult.Rejected, BigDecimal(0), reason)

  def partial(cap: BigDecimal): AllocationDecision =
    AllocationDecision(AllocationResult.Partial, cap, mediumRiskReason(cap))

  def approvedAtMediumRisk(budget: BigDecimal, cap: BigDecimal): AllocationDecision =
    AllocationDecision(AllocationResult.Approved, budget, mediumRiskReason(cap))

  private def mediumRiskReason(cap: BigDecimal): String =
    s"Accepted but at medium risk, budget capped at $cap"
