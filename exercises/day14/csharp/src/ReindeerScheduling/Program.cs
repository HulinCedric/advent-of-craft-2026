namespace ChristmasTown.Scheduling;

/// <summary>
/// Entry point demonstrating the reindeer scheduling system.
/// </summary>
public static class Program
{
    public static void Main()
    {
        var service = new ReindeerSchedulerService();

        var result = service.ScheduleStandardTeam();

        if (result.IsSuccess)
        {
            Console.WriteLine("=== Sleigh Formation ===");
            var formation = result.Formation;
            for (var i = 0; i < formation.Count; i++)
            {
                var r = formation[i];
                var label = i == 0 ? " [LEAD]" : "";
                Console.WriteLine($"  Position {i + 1}: {r.Name,-10} ({r.SpeedRating:F1} mph){label}");
            }
        }
        else
        {
            Console.Error.WriteLine("Scheduling failed: " + result.ErrorMessage);
        }
    }
}
