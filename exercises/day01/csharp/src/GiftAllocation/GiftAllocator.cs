namespace ChristmasTown.Gifts;

public class GiftAllocator
{
    private const int NoGift = 0;

    // The mayor's office reads this total for its annual report.
    private static readonly AnnualReport MayorsAnnualReport = new();

    private readonly BaseGift _baseGift = new();
    private readonly NiceListBonus _niceListBonus = new();
    private readonly SafetyToy _safetyToy = new();
    private readonly MayorsKidDouble _mayorsKidDouble = new();
    private readonly HolidaySeasonBonus _holidaySeasonBonus = new();

    private readonly AnnualReport _annualReport;

    public GiftAllocator() : this(MayorsAnnualReport)
    {
    }

    public GiftAllocator(AnnualReport annualReport) => _annualReport = annualReport;

    public int Allocate(string childName, int age, bool nice) => Allocate(new Child(childName, age, nice));

    private int Allocate(Child child)
    {
        var gifts = NoGift;
        gifts = _baseGift.ApplyTo(gifts, child);
        gifts = _niceListBonus.ApplyTo(gifts, child);
        gifts = _safetyToy.ApplyTo(gifts, child);
        gifts = _mayorsKidDouble.ApplyTo(gifts, child);
        gifts = _holidaySeasonBonus.ApplyTo(gifts, child);

        _annualReport.Record(gifts);
        return gifts;
    }

    public static int TotalGifts => MayorsAnnualReport.TotalGifts;
}
