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

    // TODO: scenario - workshops under quota come out sorted by name: Train Shop 10, Doll Shop 20, Kite Shop 30 -> Doll Shop, Kite Shop, Train Shop
    // TODO: scenario - adjustments of the same workshop are added up, returns (negative units) included: Train Shop 30, Kite Shop 60, Train Shop 30, Kite Shop -25 -> Kite Shop
}
