namespace XmasTown.Delivery;

public class DeliveryPlanner(DeliveryLedger ledger)
{
    private static readonly Courier[] Couriers =
    [
        Courier.Email,
        Courier.Drone,
        Courier.ClassicSleigh,
        Courier.MagicSleighForHeavyGifts,
        Courier.MagicSleighAcrossWater,
        Courier.MagicTruck,
    ];

    public bool Verbose { get; set; }

    public void ChooseDeliveryMethod(Gift gift, Destination destination)
    {
        if (gift is null)
        {
            return;
        }
        RecordCouriers(gift, destination);
        ReportWhenSkipped(gift, destination);
    }

    private void RecordCouriers(Gift gift, Destination destination)
    {
        foreach (var courier in Couriers.Where(courier => courier.Carries(gift, destination)))
        {
            ledger.Record(gift, courier.LedgerCode);
        }
    }

    private void ReportWhenSkipped(Gift gift, Destination destination)
    {
        if (Verbose && !Courier.MagicTruck.Carries(gift, destination))
        {
            Console.WriteLine("No destination for " + gift.Id + ", skipped");
        }
    }
}
