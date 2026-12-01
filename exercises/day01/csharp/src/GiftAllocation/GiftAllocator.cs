namespace ChristmasTown.Gifts;

public class GiftAllocator
{
    private const int NoGift = 0;

    // The mayor's office reads this total for its annual report.
    private static readonly AnnualReport MayorsAnnualReport = new();

    private static readonly IGiftRule[] GiftRulesInOrder =
    [
        new BaseGift(),
        new NiceListBonus(),
        new SafetyToy(),
        new MayorsKidDouble(),
        new HolidaySeasonBonus()
    ];

    private readonly AnnualReport _annualReport;

    public GiftAllocator() : this(MayorsAnnualReport)
    {
    }

    public GiftAllocator(AnnualReport annualReport) => _annualReport = annualReport;

    public int Allocate(string childName, int age, bool nice) => Allocate(new Child(childName, age, nice));

    private int Allocate(Child child)
    {
        var gifts = GiftRulesInOrder.Aggregate(NoGift, (giftsSoFar, rule) => rule.ApplyTo(giftsSoFar, child));

        _annualReport.Record(gifts);
        return gifts;
    }

    public static int TotalGifts => MayorsAnnualReport.TotalGifts;
}
