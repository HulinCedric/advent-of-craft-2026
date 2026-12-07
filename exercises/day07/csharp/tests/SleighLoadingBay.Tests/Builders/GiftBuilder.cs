using ChristmasTown.LoadingBay;

namespace SleighLoadingBay.Tests.Builders;

internal class GiftBuilder
{
    private readonly string _name;
    private double _kg = 1;

    private GiftBuilder(string name) => _name = name;

    public static GiftBuilder AGift() => new("gift");

    public static GiftBuilder A(string name) => new(name);

    public GiftBuilder Weighing(double kg)
    {
        _kg = kg;
        return this;
    }

    public Gift Build() => new(_name, _kg);
}
