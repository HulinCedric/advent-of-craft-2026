using ChristmasTown.LoadingBay;

namespace SleighLoadingBay.Tests.Builders;

internal class SleighLoadBuilder
{
    private GiftBuilder[] _gifts = [];

    public static SleighLoadBuilder ASleighLoad() => new();

    public SleighLoadBuilder With(params GiftBuilder[] gifts)
    {
        _gifts = gifts;
        return this;
    }

    public SleighLoad Build() => SleighLoad.From(_gifts.Select(gift => gift.Build()).ToList());
}
