namespace ChristmasTown.Scheduling;

/// <summary>
/// Base exception for all reindeer scheduling failures.
/// </summary>
public class ReindeerSchedulingException : Exception
{
    /// <summary>Initializes a new instance with a message.</summary>
    public ReindeerSchedulingException(string message)
        : base(message)
    {
    }

    /// <summary>Initializes a new instance with a message and cause.</summary>
    public ReindeerSchedulingException(string message, Exception innerException)
        : base(message, innerException)
    {
    }
}
