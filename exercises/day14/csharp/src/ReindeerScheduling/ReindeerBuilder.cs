namespace ChristmasTown.Scheduling;

/// <summary>
/// Fluent builder for constructing <see cref="IReindeer"/> instances.
/// </summary>
/// <remarks>
/// Provides a type-safe, immutable construction path for reindeer
/// entities with sensible defaults and validation.
/// <code>
/// IReindeer dasher = ReindeerBuilder.AReindeer()
///     .WithIdentifier("R-001")
///     .WithName("Dasher")
///     .WithSpeedRating(42.5)
///     .Build();
/// </code>
/// </remarks>
public class ReindeerBuilder
{
    private string? _identifier;
    private string? _name;
    private double _speedRating;
    private bool _leadReindeer;
    private bool _fitForDuty = true;

    private ReindeerBuilder()
    {
        // Use static factory method
    }

    /// <summary>Creates a new builder instance.</summary>
    public static ReindeerBuilder AReindeer() => new();

    /// <summary>Sets the unique identifier.</summary>
    public ReindeerBuilder WithIdentifier(string identifier)
    {
        _identifier = identifier;
        return this;
    }

    /// <summary>Sets the reindeer name.</summary>
    public ReindeerBuilder WithName(string name)
    {
        _name = name;
        return this;
    }

    /// <summary>Sets the speed rating in miles per hour.</summary>
    public ReindeerBuilder WithSpeedRating(double speedRating)
    {
        _speedRating = speedRating;
        return this;
    }

    /// <summary>Marks this reindeer as the lead reindeer.</summary>
    public ReindeerBuilder AsLeadReindeer()
    {
        _leadReindeer = true;
        return this;
    }

    /// <summary>Marks this reindeer as not fit for duty.</summary>
    public ReindeerBuilder UnfitForDuty()
    {
        _fitForDuty = false;
        return this;
    }

    /// <summary>Builds and returns the <see cref="IReindeer"/> instance.</summary>
    /// <exception cref="ReindeerSchedulingException">If validation fails.</exception>
    public IReindeer Build()
    {
        try
        {
            return new Reindeer(_identifier, _name, _speedRating, _leadReindeer, _fitForDuty);
        }
        catch (ArgumentException e)
        {
            throw new ReindeerSchedulingException("Failed to build reindeer: " + e.Message, e);
        }
    }
}
