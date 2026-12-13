namespace ChristmasTown.Scheduling;

/// <summary>
/// Immutable result wrapper for scheduling operations.
/// </summary>
/// <remarks>
/// Encapsulates the outcome of a scheduling attempt, including
/// success/failure status and the resulting formation.
/// </remarks>
public sealed class SchedulingResult
{
    private SchedulingResult(bool isSuccess, IReadOnlyList<IReindeer> formation, string? errorMessage)
    {
        IsSuccess = isSuccess;
        Formation = formation;
        ErrorMessage = errorMessage;
    }

    /// <summary>Gets a value indicating whether scheduling succeeded.</summary>
    public bool IsSuccess { get; }

    /// <summary>Gets the sleigh formation (empty on failure).</summary>
    public IReadOnlyList<IReindeer> Formation { get; }

    /// <summary>Gets the error message, or <c>null</c> on success.</summary>
    public string? ErrorMessage { get; }

    /// <summary>Creates a successful result.</summary>
    public static SchedulingResult Success(IReadOnlyList<IReindeer> formation) =>
        new(true, formation.ToList().AsReadOnly(), null);

    /// <summary>Creates a failed result.</summary>
    public static SchedulingResult Failure(string errorMessage) =>
        new(false, Array.Empty<IReindeer>(), errorMessage);

    /// <summary>Returns the formation or throws if this result represents a failure.</summary>
    /// <exception cref="ReindeerSchedulingException">If this result is a failure.</exception>
    public IReadOnlyList<IReindeer> GetFormationOrThrow()
    {
        if (!IsSuccess)
        {
            throw new ReindeerSchedulingException("Scheduling failed: " + ErrorMessage);
        }
        return Formation;
    }

    /// <inheritdoc/>
    public override string ToString() =>
        IsSuccess
            ? $"SchedulingResult[SUCCESS, formation={Formation.Count} reindeer]"
            : $"SchedulingResult[FAILED, error={ErrorMessage}]";
}
