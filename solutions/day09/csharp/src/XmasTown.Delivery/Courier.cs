namespace XmasTown.Delivery;

public abstract record Courier(string LedgerCode)
{
    public static readonly Courier Email = new ByEmail();
    public static readonly Courier Drone = new ByDrone();
    public static readonly Courier ClassicSleigh = new ByClassicSleigh();
    public static readonly Courier MagicSleighForHeavyGifts = new ByMagicSleighForHeavyGifts();
    public static readonly Courier MagicSleighAcrossWater = new ByMagicSleighAcrossWater();
    public static readonly Courier MagicTruck = new ByMagicTruck();

    public abstract bool Carries(Gift gift, Destination destination);

    private sealed record ByEmail() : Courier("EML")
    {
        public override bool Carries(Gift gift, Destination destination) => gift.IsDigital;
    }

    private sealed record ByDrone() : Courier("DRN")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && gift.FitsADrone;
    }

    private sealed record ByClassicSleigh() : Courier("SLG")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && gift.FitsAClassicSleigh && !gift.FitsADrone;
    }

    private sealed record ByMagicSleighForHeavyGifts() : Courier("SLG_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && !gift.FitsAClassicSleigh;
    }

    private sealed record ByMagicSleighAcrossWater() : Courier("SLG_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) => destination is { CrossesWater: true };
    }

    private sealed record ByMagicTruck() : Courier("TRK_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) => gift.IsDigital || destination is not null;
    }
}
