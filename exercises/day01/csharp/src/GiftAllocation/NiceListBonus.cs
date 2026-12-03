namespace ChristmasTown.Gifts;

public sealed class NiceListBonus : IGiftRule
{
    private const int ExtraGifts = 2;

    public int ApplyTo(int gifts, Child child) => child.IsOnNiceList ? gifts + ExtraGifts : gifts;
}
