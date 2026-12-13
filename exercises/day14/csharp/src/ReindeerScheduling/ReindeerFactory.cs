namespace ChristmasTown.Scheduling;

/// <summary>
/// Factory for creating <see cref="IReindeer"/> instances.
/// </summary>
/// <remarks>
/// Centralizes reindeer creation logic for the Christmas Town domain.
/// </remarks>
public static class ReindeerFactory
{
    /// <summary>Creates the full standard team of nine reindeer.</summary>
    /// <returns>A read-only list of nine <see cref="IReindeer"/> instances.</returns>
    public static IReadOnlyList<IReindeer> CreateStandardTeam()
    {
        var team = new List<IReindeer>
        {
            Create("Rudolph", 55.0, isLead: true),
            Create("Dasher", 42.5),
            Create("Dancer", 41.0),
            Create("Prancer", 43.2),
            Create("Vixen", 39.8),
            Create("Comet", 44.1),
            Create("Cupid", 40.5),
            Create("Donner", 42.0),
            Create("Blitzen", 41.7),
        };
        return team.AsReadOnly();
    }

    private static IReindeer Create(string name, double speed, bool isLead = false)
    {
        var builder = ReindeerBuilder.AReindeer()
            .WithIdentifier("R-" + name)
            .WithName(name)
            .WithSpeedRating(speed);
        if (isLead)
        {
            builder.AsLeadReindeer();
        }
        return builder.Build();
    }
}
