namespace ChristmasTown.Gifts;

public sealed class SafetyToy
{
    private const int AgeLimit = 13;
    private const int ExtraGifts = 1;
    private const int NoGift = 0;

    public int For(Child child) => child.Age < AgeLimit ? ExtraGifts : NoGift;
}
