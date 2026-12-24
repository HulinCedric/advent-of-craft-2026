namespace XmasTown.Delivery;

public static class DeliveryManagerHelper
{
    public const string EMAIL = "EMAIL";
    public const string CLASSIC_SLEIGH = "CLASSIC_SLEIGH";
    public const string MAGIC_SLEIGH = "MAGIC_SLEIGH";
    public const string MAGIC_TRUCK = "MAGIC_TRUCK";
    public const string DRONE = "DRONE";

    public const int NEAR_LIMIT_KM = 500;
    public const int MAX_CLASSIC_SLEIGH_WEIGHT = 30000;
    public const int DRONE_WEIGHT_LIMIT = 1000;

    // Converts a delivery mode into its short code
    public static string CodeFor(string mode)
    {
        if (mode == null)
        {
            return null;
        }
        switch (mode)
        {
            case EMAIL:
                return "EML";
            case CLASSIC_SLEIGH:
                return "SLG";
            case MAGIC_SLEIGH:
                return "SLG_MAGIC";
            case MAGIC_TRUCK:
                return "TRK_MAGIC";
            case DRONE:
                return "DRN";
            default:
                return null;
        }
    }

    public static bool IsHeavy(Gift gift)
    {
        return gift.WeightInGrams > MAX_CLASSIC_SLEIGH_WEIGHT;
    }

    public static bool FitsInADrone(Gift gift)
    {
        return !gift.IsDigital && gift.WeightInGrams < DRONE_WEIGHT_LIMIT;
    }

    public static bool IsWater(Destination destination)
    {
        return destination.CrossesSea || destination.CrossesOcean;
    }
}
