namespace ChristmasTown.Gifts;

public sealed class BaseGift : IGiftRule
{
    private const int Gift = 1;

    public int ApplyTo(int gifts, Child child) => gifts + Gift;
}
