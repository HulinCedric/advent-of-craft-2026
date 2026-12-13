namespace SantasWorkshopCreditBureau;

public enum AllocationResult { Approved, Partial, Rejected }

public class CreditBureau
{
    private const decimal MaxBudgetForLowRisk = 500m;
    private const decimal MaxBudgetForMediumRisk = 200m;
    private const int MinDeliveriesForGoodScore = 5;
    private const double MaxLateRatioForGoodScore = 0.2;

    public AllocationDecision Evaluate(CraftAllocationRequest request)
    {
        if (request.YearsOfService < 1)
            return AllocationDecision.Rejected("On probation: less than one year of service");

        var performanceScore = CalculatePerformanceScore(request);

        var riskLevel = ComputeRiskLevel(request, performanceScore);

        return MakeDecision(request, riskLevel);
    }

    private static AllocationDecision MakeDecision(CraftAllocationRequest request, string riskLevel)
    {
        return riskLevel switch
        {
            "LOW" => new AllocationDecision(AllocationResult.Approved, request.RequestedBudget),
            "MEDIUM" => request.RequestedBudget <= MaxBudgetForMediumRisk
                ? AllocationDecision.ApprovedAtMediumRisk(request.RequestedBudget, MaxBudgetForMediumRisk)
                : AllocationDecision.Partial(MaxBudgetForMediumRisk),
            _ => AllocationDecision.Rejected()
        };
    }

    private static string ComputeRiskLevel(CraftAllocationRequest request, double performanceScore)
    {
        return performanceScore switch
        {
            >= 0.8 when request.RequestedBudget <= MaxBudgetForLowRisk => "LOW",
            >= 0.5 => "MEDIUM",
            _ => "HIGH"
        };
    }

    private static double CalculatePerformanceScore(CraftAllocationRequest request)
    {
        double performanceScore;
        if (request.DeliveredProjectsLastYear == 0)
            performanceScore = 0.0;
        else
        {
            var lateRatio = (double)request.LateDeliveriesLastYear / request.DeliveredProjectsLastYear;
            var deliveryScore = request.DeliveredProjectsLastYear >= MinDeliveriesForGoodScore ? 1.0 : 0.5;
            var punctualityScore = lateRatio <= MaxLateRatioForGoodScore ? 1.0 : 0.0;
            var seniorityBonus = request.YearsOfService >= 10 ? 0.2 : 0.0;

            performanceScore = (deliveryScore + punctualityScore) / 2.0 + seniorityBonus;
        }

        return performanceScore;
    }
}
