namespace ChristmasTown.Gifts;

// Temporary: remove after the holiday season.
public sealed class HolidaySeasonBonus : IGiftRule
{
    private const int AgeLimit = 10;
    private const int ExtraGifts = 1;

    public int ApplyTo(int gifts, Child child) =>
        child is { IsOnNiceList: true, Age: < AgeLimit } ? gifts + ExtraGifts : gifts;
}
