namespace ChristmasTown.Scheduling;

/// <summary>
/// Event type enumeration.
/// </summary>
public enum SchedulingEventType
{
    Success,
    Failed,
    Started,
}

/// <summary>
/// Represents a scheduling event published during the scheduling lifecycle.
/// </summary>
public class SchedulingEvent
{
    /// <summary>Initializes a new event.</summary>
    /// <param name="type">The event type.</param>
    /// <param name="formation">The formation at time of event (may be null).</param>
    public SchedulingEvent(SchedulingEventType type, IReadOnlyList<IReindeer>? formation)
    {
        Type = type;
        Formation = formation ?? Array.Empty<IReindeer>();
        Timestamp = DateTimeOffset.UtcNow;
    }

    public SchedulingEventType Type { get; }

    public IReadOnlyList<IReindeer> Formation { get; }

    public DateTimeOffset Timestamp { get; }

    /// <inheritdoc/>
    public override string ToString() => $"SchedulingEvent[type={Type}, time={Timestamp:O}]";
}
