namespace ChristmasTown.Gifts;

// Temporary: remove after the holiday season.
public sealed class HolidaySeasonBonus
{
    private const int AgeLimit = 10;
    private const int ExtraGifts = 1;
    private const int NoGift = 0;

    public int For(Child child) => child is { IsOnNiceList: true, Age: < AgeLimit } ? ExtraGifts : NoGift;
}
