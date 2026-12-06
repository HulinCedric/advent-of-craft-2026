using ChristmasTown.Quota;

namespace ToyWorkshopQuota.Tests;

public class WorkshopQuotaTests
{
    private static Adjustment Adj(string workshop, int units) => new(workshop, units);

    [Fact]
    public void AWorkshopThatProducedLessThanFiftyUnitsIsUnderQuota()
    {
        Assert.Equal(["Doll Shop"], WorkshopQuota.WorkshopsUnderQuota([Adj("Doll Shop", 30)]));
    }

    [Fact]
    public void AWorkshopThatProducedFiftyUnitsIsNotUnderQuota()
    {
        Assert.Empty(WorkshopQuota.WorkshopsUnderQuota([Adj("Doll Shop", 50)]));
    }

    [Fact]
    public void WorkshopsUnderQuotaComeOutSortedByName()
    {
        var result = WorkshopQuota.WorkshopsUnderQuota(
            [Adj("Train Shop", 10), Adj("Doll Shop", 20), Adj("Kite Shop", 30)]);

        Assert.Equal(["Doll Shop", "Kite Shop", "Train Shop"], result);
    }

    [Fact]
    public void AdjustmentsOfTheSameWorkshopAreAddedUpReturnsIncluded()
    {
        var result = WorkshopQuota.WorkshopsUnderQuota(
            [Adj("Train Shop", 30), Adj("Kite Shop", 60), Adj("Train Shop", 30), Adj("Kite Shop", -25)]);

        Assert.Equal(["Kite Shop"], result);
    }
}
