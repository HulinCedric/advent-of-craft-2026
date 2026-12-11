namespace SantasWorkshopCreditBureau;

public enum AllocationResult { Approved, Partial, Rejected }

public record CraftAllocationRequest(
    string ElfName,
    string Project,
    decimal RequestedBudget,
    int YearsOfService,
    int DeliveredProjectsLastYear,
    int LateDeliveriesLastYear
);

public record AllocationDecision(
    AllocationResult Result,
    decimal ApprovedBudget
);

public class CreditBureau
{
    private const decimal MaxBudgetForLowRisk = 500m;
    private const decimal MaxBudgetForMediumRisk = 200m;
    private const int MinDeliveriesForGoodScore = 5;
    private const double MaxLateRatioForGoodScore = 0.2;

    public AllocationDecision Evaluate(CraftAllocationRequest request)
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

        string? riskLevel;
        if (performanceScore >= 0.8 && request.RequestedBudget <= MaxBudgetForLowRisk)
            riskLevel = "LOW";
        else
        {
            if (performanceScore >= 0.5)
                riskLevel = "MEDIUM";
            else
            {
                riskLevel = "HIGH";
            }
        }

        return riskLevel switch
        {
            "LOW" => new AllocationDecision(AllocationResult.Approved, request.RequestedBudget),
            "MEDIUM" => request.RequestedBudget <= MaxBudgetForMediumRisk
                ? new AllocationDecision(AllocationResult.Approved, request.RequestedBudget)
                : new AllocationDecision(AllocationResult.Partial, MaxBudgetForMediumRisk),
            _ => new AllocationDecision(AllocationResult.Rejected, 0m)
        };
    }
}
