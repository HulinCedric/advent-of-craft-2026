namespace ChristmasTown.Scheduling;

/// <summary>
/// Strategy interface for assigning reindeer to sleigh positions.
/// </summary>
/// <remarks>
/// Encapsulates the logic for determining which reindeer occupies
/// which position in the sleigh formation.
/// </remarks>
public interface ISleighPositionAssigner
{
    /// <summary>Assigns reindeer to sleigh positions.</summary>
    /// <returns>An ordered list where index corresponds to position (0 = lead).</returns>
    /// <exception cref="SleighCapacityException">If the team size is invalid.</exception>
    IReadOnlyList<IReindeer> AssignPositions(IReadOnlyList<IReindeer>? reindeer);
}
