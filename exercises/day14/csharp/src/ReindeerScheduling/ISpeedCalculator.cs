namespace ChristmasTown.Scheduling;

/// <summary>
/// Strategy interface for calculating effective speed of a reindeer.
/// </summary>
/// <remarks>
/// Different scheduling scenarios may require different speed calculation
/// approaches (e.g., accounting for wind, altitude, or gift load).
/// </remarks>
public interface ISpeedCalculator
{
    /// <summary>Calculates the effective speed for the given reindeer.</summary>
    double CalculateEffectiveSpeed(IReindeer reindeer);

    /// <summary>Creates a comparer that orders reindeer by effective speed, fastest first.</summary>
    IComparer<IReindeer> ToComparer() =>
        Comparer<IReindeer>.Create((a, b) => CalculateEffectiveSpeed(b).CompareTo(CalculateEffectiveSpeed(a)));
}
