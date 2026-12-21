namespace XmasTown.Water.Simulation;

/// <summary>Winter nights in Christmas Town, the same ones every run and in every language of this exercise.</summary>
internal sealed class Nights
{
    private const long WinterSeed = 2212;
    private const long Multiplier = 0x5DEECE66D;
    private const long Mask = (1L << 48) - 1;

    private long _state = (WinterSeed ^ Multiplier) & Mask;

    public static WaterNetwork Tonight() => new(10_000,
    [
        new Reading(Consumer.Homes, 1_500),
        new Reading(Consumer.Repairs, 900),
        new Reading(Consumer.Factory, 1_300),
        new Reading(Consumer.AiCooling, 2_500)
    ]);

    public WaterNetwork Next() => new(Between(500, 14_000),
    [
        new Reading(Consumer.Homes, Between(400, 2_200)),
        new Reading(Consumer.Repairs, Between(100, 1_200)),
        new Reading(Consumer.Factory, Between(300, 2_500)),
        new Reading(Consumer.AiCooling, Between(500, 3_000))
    ]);

    private int Between(int min, int max) => min + NextInt(max - min + 1);

    // Same sequence as java.util.Random, so that every stack simulates the same winter.
    private int NextInt(int bound)
    {
        if ((bound & (bound - 1)) == 0)
        {
            return (int)((bound * (long)NextBits()) >> 31);
        }

        int bits, value;
        do
        {
            bits = NextBits();
            value = bits % bound;
        } while (unchecked(bits - value + (bound - 1)) < 0);
        return value;
    }

    private int NextBits()
    {
        _state = unchecked(_state * Multiplier + 0xB) & Mask;
        return (int)(_state >> 17);
    }
}
