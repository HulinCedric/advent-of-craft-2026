namespace ChristmasTown.Scheduling;

public static class Program
{
    public static void Main()
    {
        var formation = ReindeerScheduler.Formation(ReindeerScheduler.StandardTeam);
        Console.WriteLine("=== Sleigh Formation ===");
        for (var i = 0; i < formation.Count; i++)
        {
            var r = formation[i];
            var label = i == 0 ? " [LEAD]" : "";
            Console.WriteLine($"  Position {i + 1}: {r.Name,-10} ({r.Speed:F1} mph){label}");
        }
    }
}
