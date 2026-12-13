namespace ChristmasTown.Scheduling;

/// <summary>
/// Represents a reindeer in the Christmas Town sleigh scheduling system.
/// </summary>
/// <remarks>
/// This interface defines the contract for all reindeer entities that
/// participate in the annual sleigh scheduling operation.
/// </remarks>
/// <seealso cref="Reindeer"/>
/// <seealso cref="ReindeerFactory"/>
public interface IReindeer
{
    /// <summary>Gets the unique identifier of this reindeer. Never <c>null</c>.</summary>
    string Identifier { get; }

    /// <summary>Gets the name of this reindeer. Never <c>null</c>.</summary>
    string Name { get; }

    /// <summary>Gets the speed rating of this reindeer in miles per hour. Must be greater than zero.</summary>
    double SpeedRating { get; }

    /// <summary>Gets a value indicating whether this reindeer is the lead reindeer (Rudolph).</summary>
    bool IsLeadReindeer { get; }

    /// <summary>Gets a value indicating whether this reindeer is currently fit for duty.</summary>
    bool IsFitForDuty { get; }
}
