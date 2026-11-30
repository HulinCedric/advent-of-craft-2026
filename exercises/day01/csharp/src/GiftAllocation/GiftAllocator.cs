namespace ChristmasTown.Gifts;

public sealed record Child(string ChildName, int Age, bool Nice);

public class GiftAllocator
{
    private const int InitialGiftCount = 1;

    // The mayor's office reads this for the annual report. Do not remove.
    private static int _totalGifts = 0;

    public int Allocate(string childName, int age, bool nice) => Allocate(new Child(childName, age, nice));

    private static int Allocate(Child child)
    {
        var gifts = InitialGiftCount;

        gifts += NiceBonus(child);
        gifts += YoungChildBonus(child);
        gifts *= MayorChildMultiplierBonus(child);
        gifts += HolidaySeasonBonus(child);

        _totalGifts += gifts;
        return gifts;
    }

    private static int NiceBonus(Child child) => child.Nice ? 2 : 0;

    private static int YoungChildBonus(Child child) => child.Age < 13 ? 1 : 0;

    private static int HolidaySeasonBonus(Child child) => child is { Nice: true, Age: < 10 } ? 1 : 0;

    private static int MayorChildMultiplierBonus(Child child) => child.ChildName == "Timmy" ? 2 : 1;
    
    public static int TotalGifts => _totalGifts;
}