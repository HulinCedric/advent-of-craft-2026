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

    [Fact]
    public void Should_reject_rehired_elf_on_probation_whatever_their_old_record()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 0,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(AllocationResult.Rejected, decision.Result);
        Assert.Equal(0m, decision.ApprovedBudget);
    }

    [Fact]
    public void Should_tell_rehired_elf_they_are_on_probation()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 0,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Rejected, 0m, "On probation: less than one year of service"),
            decision);
    }

    [Fact]
    public void Should_tell_medium_risk_elf_their_budget_was_capped()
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

        Assert.Equal(
            new AllocationDecision(AllocationResult.Partial, 200m, "Accepted but at medium risk, budget capped at 200"),
            decision);
    }

    [Fact]
    public void Should_tell_medium_risk_elf_their_cap_even_when_request_fits_under_it()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Tinker",
            Project: "Robotic Reindeer",
            RequestedBudget: 150m,
            YearsOfService: 3,
            DeliveredProjectsLastYear: 6,
            LateDeliveriesLastYear: 2
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Approved, 150m, "Accepted but at medium risk, budget capped at 200"),
            decision);
    }

    [Fact]
    public void Should_not_put_elf_on_probation_after_one_year_of_service()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 1,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(new AllocationDecision(AllocationResult.Approved, 400m), decision);
    }
}
