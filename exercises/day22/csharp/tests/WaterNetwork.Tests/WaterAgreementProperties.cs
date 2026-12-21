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
}
