namespace ChristmasTown.Scheduling;

/// <summary>
/// Default implementation of <see cref="ISleighPositionAssigner"/>.
/// </summary>
/// <remarks>
/// Assigns positions based on speed rating (fastest first), with the
/// lead reindeer (Rudolph) always in position 0.
/// </remarks>
public class DefaultSleighPositionAssigner : ISleighPositionAssigner
{
    private const int MinTeamSize = 2;
    private const int MaxTeamSize = 9;

    private readonly ISpeedCalculator _speedCalculator;

    /// <summary>Initializes a new instance with the default absolute speed calculator.</summary>
    public DefaultSleighPositionAssigner()
        : this(AbsoluteSpeedCalculator.Instance)
    {
    }

    /// <summary>Initializes a new instance with a custom speed calculator.</summary>
    public DefaultSleighPositionAssigner(ISpeedCalculator? speedCalculator)
    {
        _speedCalculator = speedCalculator ?? throw new ArgumentException("SpeedCalculator must not be null");
    }

    /// <inheritdoc/>
    public IReadOnlyList<IReindeer> AssignPositions(IReadOnlyList<IReindeer>? reindeer)
    {
        if (reindeer is null)
        {
            throw new SleighCapacityException("Reindeer list must not be null");
        }
        if (reindeer.Count < MinTeamSize || reindeer.Count > MaxTeamSize)
        {
            throw new SleighCapacityException(
                $"Team size must be between {MinTeamSize} and {MaxTeamSize}, got: {reindeer.Count}");
        }

        var fitReindeer = reindeer.Where(r => r.IsFitForDuty).ToList();

        if (fitReindeer.Count < MinTeamSize)
        {
            throw new SleighCapacityException($"Not enough fit reindeer for duty, got: {fitReindeer.Count}");
        }

        var sorted = fitReindeer.Order(_speedCalculator.ToComparer()).ToList();

        var result = new List<IReindeer>();
        var lead = sorted.FirstOrDefault(r => r.IsLeadReindeer) ?? sorted[0];

        result.Add(lead);
        foreach (var r in sorted)
        {
            if (!r.Equals(lead) && result.Count < MaxTeamSize)
            {
                result.Add(r);
            }
        }

        return result.AsReadOnly();
    }
}
