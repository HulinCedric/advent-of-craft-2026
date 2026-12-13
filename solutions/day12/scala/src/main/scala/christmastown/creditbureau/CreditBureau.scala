package christmastown.creditbureau

enum AllocationResult:
  case Approved, Partial, Rejected

class CreditBureau:
  private val MaxBudgetForLowRisk = BigDecimal(500)
  private val MaxBudgetForMediumRisk = BigDecimal(200)
  private val MinDeliveriesForGoodScore = 5
  private val MaxLateRatioForGoodScore = 0.2

  def evaluate(request: CraftAllocationRequest): AllocationDecision =
    if request.yearsOfService < 1 then
      return AllocationDecision.rejected("On probation: less than one year of service")

    val performanceScore = calculatePerformanceScore(request)

    val riskLevel = computeRiskLevel(request, performanceScore)

    makeDecision(request, riskLevel)

  private def makeDecision(request: CraftAllocationRequest, riskLevel: String): AllocationDecision =
    riskLevel match
      case "LOW" =>
        AllocationDecision(AllocationResult.Approved, request.requestedBudget)
      case "MEDIUM" if request.requestedBudget <= MaxBudgetForMediumRisk =>
        AllocationDecision.approvedAtMediumRisk(request.requestedBudget, MaxBudgetForMediumRisk)
      case "MEDIUM" =>
        AllocationDecision.partial(MaxBudgetForMediumRisk)
      case _ =>
        AllocationDecision.rejected()

  private def computeRiskLevel(request: CraftAllocationRequest, performanceScore: Double): String =
    if performanceScore >= 0.8 && request.requestedBudget <= MaxBudgetForLowRisk then "LOW"
    else if performanceScore >= 0.5 then "MEDIUM"
    else "HIGH"

  private def calculatePerformanceScore(request: CraftAllocationRequest): Double =
    if request.deliveredProjectsLastYear == 0 then 0.0
    else
      val lateRatio = request.lateDeliveriesLastYear.toDouble / request.deliveredProjectsLastYear
      val deliveryScore = if request.deliveredProjectsLastYear >= MinDeliveriesForGoodScore then 1.0 else 0.5
      val punctualityScore = if lateRatio <= MaxLateRatioForGoodScore then 1.0 else 0.0
      val seniorityBonus = if request.yearsOfService >= 10 then 0.2 else 0.0

      (deliveryScore + punctualityScore) / 2.0 + seniorityBonus
