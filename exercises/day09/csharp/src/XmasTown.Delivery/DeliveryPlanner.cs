namespace XmasTown.Delivery;

public class DeliveryPlanner
{
    private readonly DeliveryLedger _ledger;

    public DeliveryPlanner(DeliveryLedger ledger)
    {
        _ledger = ledger;
    }

    public bool Verbose { get; set; } = false;

    public void ChooseDeliveryMethod(Gift gift, Destination destination)
    {
        if (gift != null)
        {
            if (gift.IsDigital)
            {
                var code = DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.EMAIL);
                if (code != null)
                {
                    _ledger.Record(gift, code);
                }
            }
            if (destination != null)
            {
                if (destination.DistanceKm <= DeliveryManagerHelper.NEAR_LIMIT_KM)
                {
                    if (DeliveryManagerHelper.IsHeavy(gift))
                    {
                        _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.MAGIC_SLEIGH));
                    }
                    else if (DeliveryManagerHelper.IsLightParcel(gift))
                    {
                        _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.DRONE));
                    }
                    else
                    {
                        _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.CLASSIC_SLEIGH));
                    }
                }
                if (DeliveryManagerHelper.IsWater(destination))
                {
                    _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.MAGIC_SLEIGH));
                }
            }
            else
            {
                if (!gift.IsDigital)
                {
                    if (Verbose)
                    {
                        Console.WriteLine("No destination for " + gift.Id + ", skipped");
                    }
                    return;
                }
            }
            _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.MAGIC_TRUCK));
        }
    }
}
