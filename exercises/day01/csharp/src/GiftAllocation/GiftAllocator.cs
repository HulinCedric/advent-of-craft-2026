namespace ChristmasTown.Gifts;

public class GiftAllocator
{
    // The mayor's office reads this for the annual report. Do not remove.
    private static int _totalGifts = 0;

    private readonly NiceChildBonus _niceChildBonus = new();
    private readonly SafetyToy _safetyToy = new();
    private readonly MayorsKidDouble _mayorsKidDouble = new();

    public int Allocate(string childName, int age, bool nice) => Allocate(new Child(childName, age, nice));

    private int Allocate(Child child)
    {
        int gifts = 1;

        gifts += _niceChildBonus.For(child);

        gifts += _safetyToy.For(child);

        gifts *= _mayorsKidDouble.FactorFor(child);

        // temporary: remove after the holiday season
        if (child.IsNice && child.Age < 10)
        {
            gifts += 1;
        }

        _totalGifts += gifts;
        return gifts;
    }

    public static int TotalGifts => _totalGifts;
}
