namespace ChristmasTown.Gifts;

public class GiftAllocator
{
    private const int BaseGift = 1;

    // The mayor's office reads this for the annual report. Do not remove.
    private static int _totalGifts = 0;

    private readonly NiceChildBonus _niceChildBonus = new();
    private readonly SafetyToy _safetyToy = new();
    private readonly MayorsKidDouble _mayorsKidDouble = new();
    private readonly HolidayBonus _holidayBonus = new();

    public int Allocate(string childName, int age, bool nice) => Allocate(new Child(childName, age, nice));

    private int Allocate(Child child)
    {
        int gifts = BaseGift;

        gifts += _niceChildBonus.For(child);

        gifts += _safetyToy.For(child);

        gifts *= _mayorsKidDouble.FactorFor(child);

        gifts += _holidayBonus.For(child);

        _totalGifts += gifts;
        return gifts;
    }

    public static int TotalGifts => _totalGifts;
}
