namespace ChristmasTown.Scheduling;

/// <summary>
/// Default speed calculator that uses the reindeer's base speed rating.
/// </summary>
public sealed class AbsoluteSpeedCalculator : ISpeedCalculator
{
    private static readonly AbsoluteSpeedCalculator SingletonInstance = new();

    private AbsoluteSpeedCalculator()
    {
        // Singleton
    }

    /// <summary>Gets the singleton instance.</summary>
    public static AbsoluteSpeedCalculator Instance => SingletonInstance;

    /// <inheritdoc/>
    public double CalculateEffectiveSpeed(IReindeer reindeer) => reindeer.SpeedRating;
}
