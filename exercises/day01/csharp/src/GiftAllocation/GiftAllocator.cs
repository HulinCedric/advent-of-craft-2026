namespace ChristmasTown.Gifts;

public class GiftAllocator
{
    private const int BaseGift = 1;

    // The mayor's office reads this total for its annual report.
    private static readonly AnnualReport MayorsAnnualReport = new();

    private readonly NiceListBonus _niceListBonus = new();
    private readonly SafetyToy _safetyToy = new();
    private readonly MayorsKidDouble _mayorsKidDouble = new();
    private readonly HolidaySeasonBonus _holidaySeasonBonus = new();

    public int Allocate(string childName, int age, bool nice) => Allocate(new Child(childName, age, nice));

    private int Allocate(Child child)
    {
        var gifts = (BaseGift + _niceListBonus.For(child) + _safetyToy.For(child))
                    * _mayorsKidDouble.FactorFor(child)
                    + _holidaySeasonBonus.For(child);

        MayorsAnnualReport.Record(gifts);
        return gifts;
    }

    public static int TotalGifts => MayorsAnnualReport.TotalGifts;
}
