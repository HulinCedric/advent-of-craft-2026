namespace SantasWorkshopCreditBureau;

public record AllocationDecision(
    AllocationResult Result,
    decimal ApprovedBudget,
    string Reason = ""
)
{
    public static AllocationDecision Rejected(string reason = "")
        => new(AllocationResult.Rejected, 0m, reason);

    public static AllocationDecision Partial(decimal cap)
        => new(AllocationResult.Partial, cap, MediumRiskReason(cap));

    public static AllocationDecision ApprovedAtMediumRisk(decimal budget, decimal cap)
        => new(AllocationResult.Approved, budget, MediumRiskReason(cap));

    private static string MediumRiskReason(decimal cap)
        => $"Accepted but at medium risk, budget capped at {cap}";
}