namespace ChristmasTown.Gifts;

public sealed class NiceChildBonus
{
    private const int ExtraGifts = 2;

    public int For(Child child) => child.IsNice ? ExtraGifts : 0;
}
