namespace XmasTown.Delivery.Tests;

public sealed class GiftBuilder
{
    private readonly bool _isDigital;
    private int _weightInGrams = 1200;

    private GiftBuilder(bool isDigital)
    {
        _isDigital = isDigital;
    }

    public static GiftBuilder AParcel() => new(isDigital: false);

    public static GiftBuilder ADigitalGift() => new(isDigital: true);

    public GiftBuilder Weighing(int grams)
    {
        _weightInGrams = grams;
        return this;
    }

    public Gift Build() => new("G001", "Gift", _weightInGrams, _isDigital);

    public static implicit operator Gift(GiftBuilder builder) => builder.Build();
}
