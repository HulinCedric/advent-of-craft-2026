namespace ChristmasTown.Scheduling;

/// <summary>
/// Default implementation of the <see cref="IReindeer"/> interface.
/// </summary>
/// <remarks>
/// Encapsulates the state of a single reindeer entity within the
/// Christmas Town scheduling domain.
/// </remarks>
public class Reindeer : IReindeer
{
    /// <summary>
    /// Initializes a new instance of the <see cref="Reindeer"/> class.
    /// </summary>
    /// <param name="identifier">The unique identifier.</param>
    /// <param name="name">The reindeer name.</param>
    /// <param name="speedRating">The speed in mph.</param>
    /// <param name="leadReindeer">Whether this is the lead reindeer.</param>
    /// <param name="fitForDuty">Whether fit for duty.</param>
    /// <exception cref="ArgumentException">If any parameter is invalid.</exception>
    public Reindeer(string? identifier, string? name, double speedRating, bool leadReindeer, bool fitForDuty)
    {
        if (string.IsNullOrWhiteSpace(identifier))
        {
            throw new ArgumentException("Reindeer identifier must not be null or blank");
        }
        if (string.IsNullOrWhiteSpace(name))
        {
            throw new ArgumentException("Reindeer name must not be null or blank");
        }
        if (speedRating <= 0)
        {
            throw new ArgumentException($"Speed rating must be positive, got: {speedRating}");
        }
        Identifier = identifier;
        Name = name;
        SpeedRating = speedRating;
        IsLeadReindeer = leadReindeer;
        IsFitForDuty = fitForDuty;
    }

    /// <inheritdoc/>
    public string Identifier { get; }

    /// <inheritdoc/>
    public string Name { get; }

    /// <inheritdoc/>
    public double SpeedRating { get; }

    /// <inheritdoc/>
    public bool IsLeadReindeer { get; }

    /// <inheritdoc/>
    public bool IsFitForDuty { get; }

    /// <inheritdoc/>
    public override string ToString() =>
        $"Reindeer[id={Identifier}, name={Name}, speed={SpeedRating:F1}, lead={IsLeadReindeer}, fit={IsFitForDuty}]";

    /// <inheritdoc/>
    public override bool Equals(object? obj)
    {
        if (ReferenceEquals(this, obj)) return true;
        if (obj is null || GetType() != obj.GetType()) return false;
        return Identifier == ((Reindeer)obj).Identifier;
    }

    /// <inheritdoc/>
    public override int GetHashCode() => Identifier.GetHashCode();
}
