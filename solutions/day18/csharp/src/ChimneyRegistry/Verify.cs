using Microsoft.Data.Sqlite;
using static ChristmasTown.Registry.RegistryDb;

namespace ChristmasTown.Registry;

public static class Verify
{
    private record RouteResult(string Route, long Stops, long Stuck);

    // The sleigh lands on every roof of its route and checks each flue it sees against the registry.
    // A BRICKED flue is skipped. A flue the registry does not know is tried, and Santa gets stuck in it.
    public static bool ReplayRoutes(SqliteConnection db)
    {
        db.Exec($"ATTACH DATABASE {Quote(RoutesFile())} AS routes");
        try
        {
            const string known = "(SELECT address, flue FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)";

            var results = new List<RouteResult>();
            using (var query = db.CreateCommand())
            {
                query.CommandText = $"""
                    SELECT s.route AS route, COUNT(*) AS stops, SUM(k.address IS NULL) AS stuck
                      FROM routes.stop s LEFT JOIN {known} k ON k.address = s.address AND k.flue = s.flue
                     GROUP BY s.route ORDER BY s.route
                    """;
                using var reader = query.ExecuteReader();
                while (reader.Read()) results.Add(new RouteResult(reader.GetString(0), reader.GetInt64(1), reader.GetInt64(2)));
            }

            var examples = new List<(string Address, string Flue)>();
            using (var query = db.CreateCommand())
            {
                query.CommandText = $"""
                    SELECT s.address AS address, s.flue AS flue
                      FROM routes.stop s LEFT JOIN {known} k ON k.address = s.address AND k.flue = s.flue
                     WHERE k.address IS NULL ORDER BY s.route, s.seq LIMIT 5
                    """;
                using var reader = query.ExecuteReader();
                while (reader.Read()) examples.Add((reader.GetString(0), reader.GetString(1)));
            }

            var total = results.Sum(r => r.Stops);
            Console.WriteLine($"Replaying tonight's routes ({results.Count} routes, {Count(total)} roof stops)");
            foreach (var r in results)
            {
                var verdict = r.Stuck == 0 ? "OK" : $"STUCK in {Count(r.Stuck)} chimneys";
                Console.WriteLine($"  route {r.Route,-10} {Count(r.Stops),8} stops   {verdict}");
            }
            foreach (var (address, flue) in examples)
            {
                Console.WriteLine($"  stuck: {address}: flue {flue} is on the roof, not in the registry");
            }

            var duplicates = db.Scalar("""
                SELECT COALESCE(SUM(n - 1), 0) AS n FROM
                  (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue HAVING COUNT(*) > 1)
                """);
            Console.WriteLine($"duplicates left (same address + same flue): {Count(duplicates)}");

            return results.All(r => r.Stuck == 0);
        }
        finally
        {
            db.Exec("DETACH DATABASE routes");
        }
    }

    // Last night's registry is rebuilt in memory and compared with this one, ignoring deleted_at.
    public static bool RestoreCheck(string registryPath)
    {
        long missing, extra;
        using (var original = Connect(":memory:"))
        {
            Seed.WriteChimneys(original, World.Build().Chimneys);
            original.Exec($"ATTACH DATABASE {Quote(registryPath)} AS current");
            const string columns = "id, address, flue, status, surveyed_in";
            long Difference(string from, string minus) => original.Scalar(
                $"SELECT COUNT(*) AS n FROM (SELECT {columns} FROM {from}.chimney EXCEPT SELECT {columns} FROM {minus}.chimney)");
            missing = Difference("main", "current");
            extra = Difference("current", "main");
        }

        if (missing == 0 && extra == 0)
        {
            Console.WriteLine("restore check: every chimney of last night's registry can be brought back");
            return true;
        }
        Console.WriteLine($"restore check: {Count(missing)} chimneys of last night's registry are gone for good");
        if (extra > 0) Console.WriteLine($"restore check: {Count(extra)} rows were not in last night's registry");
        return false;
    }
}
