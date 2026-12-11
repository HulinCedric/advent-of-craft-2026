namespace ChristmasTown.Gifts;

public sealed class AnnualReport
{
    public int TotalGifts { get; private set; }

    public void Record(int gifts) => TotalGifts += gifts;
}
