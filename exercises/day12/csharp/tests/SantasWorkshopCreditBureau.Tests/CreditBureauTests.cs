namespace SantasWorkshopCreditBureau.Tests;

public class CreditBureauTests
{
    private readonly CreditBureau _bureau = new();

    [Fact]
    public void Should_approve_when_elf_has_good_record()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Jingle",
            Project: "Deluxe Train Set",
            RequestedBudget: 400m,
            YearsOfService: 12,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(AllocationResult.Approved, decision.Result);
    }

    [Fact]
    public void Should_return_full_budget_when_approved()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Jingle",
            Project: "Deluxe Train Set",
            RequestedBudget: 400m,
            YearsOfService: 12,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(400m, decision.ApprovedBudget);
    }

    [Fact]
    public void Should_partially_approve_when_medium_risk_and_budget_too_high()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Tinker",
            Project: "Robotic Reindeer",
            RequestedBudget: 350m,
            YearsOfService: 3,
            DeliveredProjectsLastYear: 6,
            LateDeliveriesLastYear: 2
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(AllocationResult.Partial, decision.Result);
        Assert.Equal(200m, decision.ApprovedBudget);
    }

    [Fact]
    public void Should_reject_when_elf_has_poor_record()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Grumble",
            Project: "Experimental Snow Globe",
            RequestedBudget: 300m,
            YearsOfService: 1,
            DeliveredProjectsLastYear: 2,
            LateDeliveriesLastYear: 2
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(AllocationResult.Rejected, decision.Result);
        Assert.Equal(0m, decision.ApprovedBudget);
    }

    [Fact]
    public void Should_reject_when_elf_delivered_nothing()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Grumble",
            Project: "Experimental Snow Globe",
            RequestedBudget: 100m,
            YearsOfService: 2,
            DeliveredProjectsLastYear: 0,
            LateDeliveriesLastYear: 0
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(AllocationResult.Rejected, decision.Result);
    }
}
