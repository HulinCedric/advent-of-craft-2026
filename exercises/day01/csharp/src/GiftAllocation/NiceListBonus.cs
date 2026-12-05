namespace ChristmasTown.Gifts;

public sealed class NiceListBonus
{
    private const int ExtraGifts = 2;
    private const int NoGift = 0;

    public int For(Child child) => child.IsOnNiceList ? ExtraGifts : NoGift;
}
