using ChristmasTown.LoadingBay;

namespace SleighLoadingBay.Tests.Builders;

internal class SleighLoadBuilder
{
    private GiftBuilder[] _gifts = [];
    private int _reindeer = 5;

    public static SleighLoadBuilder ASleighLoad() => new();

    public SleighLoadBuilder With(params GiftBuilder[] gifts)
    {
        _gifts = gifts;
        return this;
    }

    public SleighLoadBuilder PulledBy(int reindeer)
    {
        _reindeer = reindeer;
        return this;
    }

    public SleighLoad Build() => SleighLoad.From(_gifts.Select(gift => gift.Build()).ToList(), _reindeer);
}
