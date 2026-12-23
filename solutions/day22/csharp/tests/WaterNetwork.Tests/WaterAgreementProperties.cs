using FsCheck.Xunit;

namespace XmasTown.Water.Tests;

/// <summary>
/// Properties hold for every input FsCheck generates (1,000 tries here), not just for a few examples.
/// When one fails, FsCheck shrinks the input to a small counterexample and prints it.
/// </summary>
[Properties(Arbitrary = [typeof(Generators)], MaxTest = 1_000)]
public class WaterAgreementProperties
{
    [Property]
    public void Nobody_receives_more_than_they_asked_for(Reservoir reservoir, Proposals proposals)
    {
        var night = Distribution.Distribute(reservoir.Litres, proposals.All);

        Assert.All(proposals.All, proposal =>
            Assert.True(night.Delivered(proposal.Consumer) <= proposal.RequestedLitres));
    }

    [Property]
    public void Article_I_every_litre_is_accounted_for(Reservoir reservoir, Proposals proposals)
    {
        var night = Distribution.Distribute(reservoir.Litres, proposals.All);

        Assert.True(night.RemainingLitres >= 0);
        Assert.Equal(reservoir.Litres, night.TotalDelivered + night.RemainingLitres);
    }

    [Property]
    public void Article_II_essential_needs_come_first(Reservoir reservoir, Proposals proposals)
    {
        var night = Distribution.Distribute(reservoir.Litres, proposals.All);

        AssertEssentialsComeFirst(proposals.All, night);
    }

    [Property]
    public void Article_III_the_ai_cannot_decide_for_the_town(
        Reservoir reservoir, Proposals proposals, Priority selfAssigned)
    {
        var askedDifferently = proposals.All
            .Select(proposal => proposal.Consumer == Consumer.AiCooling
                ? proposal with { Priority = selfAssigned }
                : proposal)
            .ToList();

        var night = Distribution.Distribute(reservoir.Litres, proposals.All);
        var otherNight = Distribution.Distribute(reservoir.Litres, askedDifferently);

        Assert.All(Enum.GetValues<Consumer>(), consumer =>
            Assert.Equal(night.Delivered(consumer), otherNight.Delivered(consumer)));
    }

    [Property]
    public void The_town_keeps_its_promises_every_night(WaterNetwork network)
    {
        var optimizer = new ForecastOptimizer();

        var night = new ChristmasTown(optimizer).Night(network);

        Assert.Equal(network.ReservoirLitres, night.TotalDelivered + night.RemainingLitres);
        AssertEssentialsComeFirst(optimizer.Recommend(network), night);
    }

    private static void AssertEssentialsComeFirst(IReadOnlyList<AllocationProposal> proposals, NightResult night)
    {
        var essentialsShort = proposals
            .Where(proposal => proposal.Consumer.Need == Need.Essential)
            .Any(proposal => night.Delivered(proposal.Consumer) < proposal.RequestedLitres);

        if (essentialsShort)
        {
            Assert.All(proposals.Where(proposal => proposal.Consumer.Need == Need.Discretionary), proposal =>
                Assert.Equal(0, night.Delivered(proposal.Consumer)));
        }
    }
}
