// Alberon's judge. It rebuilds last night's registry in a temporary folder, runs your tidy on it
// (the `tidy` command of the CLI with your tidy-rules.sql), then checks the result with its own queries.
using System.Diagnostics;
using System.Globalization;
using Microsoft.Data.Sqlite;

namespace ChristmasTown.Registry;

public sealed class TidiedRegistry : IDisposable
{
    private static readonly string Project = FindProject();

    public string Data { get; } = Directory.CreateTempSubdirectory("chimney-registry-").FullName;
    public SqliteConnection Registry { get; }

    public TidiedRegistry()
    {
        Run("seed");
        Run("tidy");
        Registry = new SqliteConnection(new SqliteConnectionStringBuilder
        {
            DataSource = Path.Combine(Data, "registry.db"),
            Pooling = false,
        }.ToString());
        Registry.Open();
        using var attach = Registry.CreateCommand();
        attach.CommandText = $"ATTACH DATABASE '{Path.Combine(Data, "routes.db").Replace("'", "''")}' AS routes";
        attach.ExecuteNonQuery();
    }

    // The folder that holds tidy-rules.sql: the CLI runs from there, as you run it yourself.
    private static string FindProject()
    {
        for (var dir = new DirectoryInfo(AppContext.BaseDirectory); dir is not null; dir = dir.Parent)
        {
            if (File.Exists(Path.Combine(dir.FullName, "tidy-rules.sql"))) return dir.FullName;
        }
        throw new InvalidOperationException("tidy-rules.sql not found above " + AppContext.BaseDirectory);
    }

    private void Run(params string[] args)
    {
        var start = new ProcessStartInfo(Environment.GetEnvironmentVariable("DOTNET_HOST_PATH") ?? "dotnet")
        {
            WorkingDirectory = Project,
            RedirectStandardOutput = true,
            RedirectStandardError = true,
        };
        start.ArgumentList.Add(Path.Combine(AppContext.BaseDirectory, "ChimneyRegistry.dll"));
        foreach (var arg in args) start.ArgumentList.Add(arg);
        start.Environment["REGISTRY_DATA"] = Data;

        using var process = Process.Start(start)!;
        var output = process.StandardOutput.ReadToEndAsync();
        var error = process.StandardError.ReadToEndAsync();
        process.WaitForExit();
        if (process.ExitCode != 0)
        {
            throw new InvalidOperationException(
                $"`{string.Join(' ', args)}` failed (exit {process.ExitCode}):\n{output.Result}{error.Result}");
        }
    }

    public long Scalar(string sql)
    {
        using var command = Registry.CreateCommand();
        command.CommandText = sql;
        return Convert.ToInt64(command.ExecuteScalar(), CultureInfo.InvariantCulture);
    }

    public void Dispose()
    {
        Registry?.Dispose();
        Directory.Delete(Data, recursive: true);
    }
}

public class TheTidiedRegistry(TidiedRegistry tidied) : IClassFixture<TidiedRegistry>
{
    private static string N(long n) => n.ToString("N0", CultureInfo.InvariantCulture);

    [Fact(DisplayName = "tonight's sleigh routes: no flue on a roof is missing from the registry")]
    public void Tonights_sleigh_routes_find_every_flue()
    {
        var stuck = tidied.Scalar("""
            SELECT COUNT(*) AS n FROM routes.stop s
              LEFT JOIN (SELECT DISTINCT address, flue FROM chimney WHERE deleted_at IS NULL) c
                ON c.address = s.address AND c.flue = s.flue
             WHERE c.address IS NULL
            """);
        Assert.True(stuck == 0, $"roof stops where Santa would get stuck: {N(stuck)}");
    }

    [Fact(DisplayName = "the real duplicates are gone (same address and same flue)")]
    public void The_real_duplicates_are_gone()
    {
        var duplicates = tidied.Scalar("""
            SELECT COALESCE(SUM(n - 1), 0) AS n FROM
              (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)
            """);
        Assert.True(duplicates == 0, $"duplicate rows still live: {N(duplicates)}");
    }

    [Fact(DisplayName = "every chimney of last night's registry can still be brought back")]
    public void Every_chimney_of_last_night_can_be_brought_back()
    {
        var now = new Dictionary<long, (string Address, string Flue, string Status, long SurveyedIn)>();
        using (var query = tidied.Registry.CreateCommand())
        {
            query.CommandText = "SELECT id, address, flue, status, surveyed_in FROM chimney ORDER BY id";
            using var reader = query.ExecuteReader();
            while (reader.Read())
            {
                now[reader.GetInt64(0)] = (reader.GetString(1), reader.GetString(2), reader.GetString(3), reader.GetInt64(4));
            }
        }
        var original = World.Build().Chimneys;
        var goneForGood = original.Count(c => !now.TryGetValue(c.Id, out var r) || r != (c.Address, c.Flue, c.Status, c.SurveyedIn));

        Assert.True(goneForGood == 0, $"chimneys of last night's registry that are gone for good: {N(goneForGood)}");
        Assert.True(now.Count == original.Count, $"rows in the registry: {N(now.Count)}, expected {N(original.Count)}");
    }
}
