namespace ChristmasTown.Gifts;

public sealed class SafetyToy
{
    private const int AgeLimit = 13;
    private const int ExtraGifts = 1;

    public int For(Child child) => child.Age < AgeLimit ? ExtraGifts : 0;
}
