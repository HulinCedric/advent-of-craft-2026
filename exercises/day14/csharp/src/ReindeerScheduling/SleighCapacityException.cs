namespace ChristmasTown.Scheduling;

/// <summary>
/// Thrown when the sleigh team size is outside acceptable bounds.
/// </summary>
public class SleighCapacityException : ReindeerSchedulingException
{
    /// <summary>Initializes a new instance with a message.</summary>
    public SleighCapacityException(string message)
        : base(message)
    {
    }
}
