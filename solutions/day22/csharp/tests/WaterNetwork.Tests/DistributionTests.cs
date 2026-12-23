namespace XmasTown.Water.Tests;

public class DistributionTests
{
    [Fact]
    public void Everyone_is_served_when_the_reservoir_is_full()
    {
        var night = Distribution.Distribute(10_000,
        [
            new AllocationProposal(Consumer.Homes, 1_200, Priority.High),
            new AllocationProposal(Consumer.Repairs, 500, Priority.Normal),
            new AllocationProposal(Consumer.Factory, 1_300, Priority.Normal)
        ]);

        Assert.Equal(1_200, night.Delivered(Consumer.Homes));
        Assert.Equal(500, night.Delivered(Consumer.Repairs));
        Assert.Equal(1_300, night.Delivered(Consumer.Factory));
        Assert.Equal(7_000, night.RemainingLitres);
    }

    [Fact]
    public void Higher_priority_is_served_first()
    {
        var night = Distribution.Distribute(4_000,
        [
            new AllocationProposal(Consumer.Factory, 3_000, Priority.Low),
            new AllocationProposal(Consumer.Homes, 3_000, Priority.Critical)
        ]);

        Assert.Equal(3_000, night.Delivered(Consumer.Homes));
        Assert.Equal(1_000, night.Delivered(Consumer.Factory));
    }

    [Fact]
    public void A_shortage_is_shared_in_proportion_to_the_requests()
    {
        var night = Distribution.Distribute(3_000,
        [
            new AllocationProposal(Consumer.Homes, 2_000, Priority.Normal),
            new AllocationProposal(Consumer.Repairs, 4_000, Priority.Normal)
        ]);

        Assert.Equal(1_000, night.Delivered(Consumer.Homes));
        Assert.Equal(2_000, night.Delivered(Consumer.Repairs));
        Assert.Equal(0, night.RemainingLitres);
    }

    [Fact]
    public void A_litre_that_cannot_be_split_stays_in_the_reservoir()
    {
        var night = Distribution.Distribute(1,
        [
            new AllocationProposal(Consumer.Homes, 2, Priority.Critical),
            new AllocationProposal(Consumer.Repairs, 2, Priority.Critical)
        ]);

        Assert.Equal(1, night.TotalDelivered + night.RemainingLitres);
    }

    [Fact]
    public void Homes_get_a_margin_on_cold_nights()
    {
        var town = new ChristmasTown(new ForecastOptimizer());

        var night = town.Night(new WaterNetwork(20_000,
        [
            new Reading(Consumer.Homes, 1_000),
            new Reading(Consumer.Repairs, 400)
        ]));

        Assert.Equal(1_100, night.Delivered(Consumer.Homes));
        Assert.Equal(400, night.Delivered(Consumer.Repairs));
    }
}
