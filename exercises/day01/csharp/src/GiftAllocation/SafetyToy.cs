namespace ChristmasTown.Gifts;

public sealed class SafetyToy : IGiftRule
{
    private const int AgeLimit = 13;
    private const int ExtraGifts = 1;

    public int ApplyTo(int gifts, Child child) => child.Age < AgeLimit ? gifts + ExtraGifts : gifts;
}
