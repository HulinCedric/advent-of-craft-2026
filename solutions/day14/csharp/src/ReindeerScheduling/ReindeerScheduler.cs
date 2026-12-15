namespace ChristmasTown.Scheduling;

public static class ReindeerScheduler
{
    public static readonly IReadOnlyList<Reindeer> StandardTeam =
    [
        new("Rudolph", 55.0, true),
        new("Comet", 44.1, true),
        new("Prancer", 43.2, true),
        new("Dasher", 42.5, true),
        new("Donner", 42.0, true),
        new("Blitzen", 41.7, true),
        new("Dancer", 41.0, true),
        new("Cupid", 40.5, true),
        new("Vixen", 39.8, true),
    ];

    public static IReadOnlyList<Reindeer> Formation(IReadOnlyList<Reindeer>? team)
    {
        if (team is null || team.Count < 2 || team.Count > 9)
        {
            throw new ArgumentException($"Team size must be 2-9, got: {team?.Count ?? 0}");
        }
        var formation = team
            .Where(r => r.FitForDuty)
            .OrderBy(r => r.Name != "Rudolph")
            .ThenByDescending(r => r.Speed)
            .ToList();
        if (formation.Count < 2)
        {
            throw new ArgumentException($"Not enough fit reindeer for duty, got: {formation.Count}");
        }
        return formation;
    }
}
