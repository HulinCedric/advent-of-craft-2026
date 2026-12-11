package christmastown.creditbureau

enum AllocationResult:
  case Approved, Partial, Rejected

case class CraftAllocationRequest(
    elfName: String,
    project: String,
    requestedBudget: BigDecimal,
    yearsOfService: Int,
    deliveredProjectsLastYear: Int,
    lateDeliveriesLastYear: Int
)

case class AllocationDecision(result: AllocationResult, approvedBudget: BigDecimal)

class CreditBureau:
  private val MaxBudgetForLowRisk = BigDecimal(500)
  private val MaxBudgetForMediumRisk = BigDecimal(200)
  private val MinDeliveriesForGoodScore = 5
  private val MaxLateRatioForGoodScore = 0.2

  def evaluate(request: CraftAllocationRequest): AllocationDecision =
    var performanceScore = 0.0
    if request.deliveredProjectsLastYear == 0 then performanceScore = 0.0
    else
      val lateRatio = request.lateDeliveriesLastYear.toDouble / request.deliveredProjectsLastYear
      val deliveryScore = if request.deliveredProjectsLastYear >= MinDeliveriesForGoodScore then 1.0 else 0.5
      val punctualityScore = if lateRatio <= MaxLateRatioForGoodScore then 1.0 else 0.0
      val seniorityBonus = if request.yearsOfService >= 10 then 0.2 else 0.0

      performanceScore = (deliveryScore + punctualityScore) / 2.0 + seniorityBonus

    var riskLevel: String = null
    if performanceScore >= 0.8 && request.requestedBudget <= MaxBudgetForLowRisk then riskLevel = "LOW"
    else
      if performanceScore >= 0.5 then riskLevel = "MEDIUM"
      else riskLevel = "HIGH"

    riskLevel match
      case "LOW" =>
        AllocationDecision(AllocationResult.Approved, request.requestedBudget)
      case "MEDIUM" if request.requestedBudget <= MaxBudgetForMediumRisk =>
        AllocationDecision(AllocationResult.Approved, request.requestedBudget)
      case "MEDIUM" =>
        AllocationDecision(AllocationResult.Partial, MaxBudgetForMediumRisk)
      case _ =>
        AllocationDecision(AllocationResult.Rejected, BigDecimal(0))
