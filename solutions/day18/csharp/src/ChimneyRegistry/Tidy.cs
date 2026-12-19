using System.Globalization;
using System.Text.RegularExpressions;
using Microsoft.Data.Sqlite;
using static ChristmasTown.Registry.RegistryDb;

namespace ChristmasTown.Registry;

public record Rule(string Name, string Sql);

public record PlannedRule(Rule Rule, IReadOnlyList<long> Ids);

public static partial class Tidy
{
    [GeneratedRegex(@"^--\s*rule:\s*(.+)$")]
    private static partial Regex RuleHeader();

    public static IReadOnlyList<Rule> LoadRules(string file)
    {
        var rules = new List<(string Name, System.Text.StringBuilder Sql)>();
        foreach (var line in File.ReadAllText(file).Split('\n').Select(l => l.TrimEnd('\r')))
        {
            var header = RuleHeader().Match(line);
            if (header.Success)
            {
                rules.Add((header.Groups[1].Value.Trim(), new System.Text.StringBuilder()));
            }
            else if (rules.Count > 0 && !line.Trim().StartsWith("--"))
            {
                rules[^1].Sql.Append(line).Append('\n');
            }
        }
        return rules
            .Select(r => new Rule(r.Name, r.Sql.ToString()))
            .Where(r => r.Sql.Trim() != "")
            .ToList();
    }

    // Only live rows can be tidied: rows already marked with deleted_at are skipped.
    public static IReadOnlyList<PlannedRule> PlanTidy(SqliteConnection db, IEnumerable<Rule> rules) =>
        rules.Select(rule =>
        {
            var sql = Regex.Replace(rule.Sql.Trim(), @";\s*$", "");
            using var query = db.CreateCommand();
            query.CommandText =
                $"SELECT r.id AS id FROM ({sql}) r JOIN chimney c ON c.id = r.id WHERE c.deleted_at IS NULL ORDER BY r.id";
            var ids = new List<long>();
            using (var reader = query.ExecuteReader())
            {
                while (reader.Read()) ids.Add(reader.GetInt64(0));
            }
            return new PlannedRule(rule, ids.Distinct().ToList());
        }).ToList();

    public static IReadOnlyList<long> PrintPlan(SqliteConnection db, IReadOnlyList<PlannedRule> plan)
    {
        db.Exec("DROP TABLE IF EXISTS temp.tidy_plan; CREATE TEMP TABLE tidy_plan (id INTEGER PRIMARY KEY)");
        using (var transaction = db.BeginTransaction())
        using (var add = db.CreateCommand())
        {
            add.CommandText = "INSERT OR IGNORE INTO temp.tidy_plan (id) VALUES ($id)";
            var id = add.Parameters.Add("$id", SqliteType.Integer);
            foreach (var p in plan)
            {
                foreach (var planned in p.Ids)
                {
                    id.Value = planned;
                    add.ExecuteNonQuery();
                }
            }
            transaction.Commit();
        }

        using var sample = db.CreateCommand();
        sample.CommandText = "SELECT id, address, flue, status FROM chimney WHERE id = $id";
        var sampleId = sample.Parameters.Add("$id", SqliteType.Integer);
        using var stays = db.CreateCommand();
        stays.CommandText = """
            SELECT flue FROM chimney WHERE address = $address AND deleted_at IS NULL
               AND id NOT IN (SELECT id FROM temp.tidy_plan) ORDER BY flue
            """;
        var staysAddress = stays.Parameters.Add("$address", SqliteType.Text);

        foreach (var (rule, ids) in plan)
        {
            Console.WriteLine($"  {rule.Name,-48} {"-" + Count(ids.Count),9}");
            foreach (var planned in ids.Take(3))
            {
                sampleId.Value = planned;
                long rowId;
                string address, flue, status;
                using (var row = sample.ExecuteReader())
                {
                    row.Read();
                    (rowId, address, flue, status) = (row.GetInt64(0), row.GetString(1), row.GetString(2), row.GetString(3));
                }
                staysAddress.Value = address;
                var left = new List<string>();
                using (var reader = stays.ExecuteReader())
                {
                    while (reader.Read()) left.Add(reader.GetString(0));
                }
                var context = left.Count == 0
                    ? "nothing left at this address"
                    : $"stays at this address: flue {string.Join(", ", left)}";
                Console.WriteLine($"      #{rowId}  {address}  flue {flue}  {status}   ({context})");
            }
        }

        var total = db.Scalar("SELECT COUNT(*) AS n FROM temp.tidy_plan");
        var live = db.Scalar("SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL");
        Console.WriteLine($"  {"TOTAL",-48} {"-" + Count(total),9}");
        Console.WriteLine($"  live chimneys: {Count(live)} -> {Count(live - total)}");

        using var all = db.CreateCommand();
        all.CommandText = "SELECT id FROM temp.tidy_plan ORDER BY id";
        var planIds = new List<long>();
        using (var reader = all.ExecuteReader())
        {
            while (reader.Read()) planIds.Add(reader.GetInt64(0));
        }
        return planIds;
    }

    public static string ApplyTidy(SqliteConnection db, IReadOnlyList<long> ids)
    {
        var run = $"tidy-{DateTime.UtcNow.ToString("yyyy-MM-dd'T'HH:mm:ss.fff'Z'", CultureInfo.InvariantCulture)}";
        using var transaction = db.BeginTransaction();
        using var mark = db.CreateCommand();
        mark.CommandText = "UPDATE chimney SET deleted_at = $run WHERE id = $id AND deleted_at IS NULL";
        mark.Parameters.AddWithValue("$run", run);
        var id = mark.Parameters.Add("$id", SqliteType.Integer);
        foreach (var planned in ids)
        {
            id.Value = planned;
            mark.ExecuteNonQuery();
        }
        transaction.Commit();
        Console.WriteLine($"tidied {Count(ids.Count)} chimneys (run {run})");
        Console.WriteLine($"undo with: dotnet run --project src/ChimneyRegistry -- undo {run}");
        return run;
    }

    public static void Undo(SqliteConnection db, string? run)
    {
        string? target = run;
        if (target is null)
        {
            using var latest = db.CreateCommand();
            latest.CommandText = "SELECT MAX(deleted_at) AS run FROM chimney";
            target = latest.ExecuteScalar() as string;
        }
        if (string.IsNullOrEmpty(target))
        {
            Console.WriteLine("Nothing to undo.");
            return;
        }
        using var restore = db.CreateCommand();
        restore.CommandText = "UPDATE chimney SET deleted_at = NULL WHERE deleted_at = $run";
        restore.Parameters.AddWithValue("$run", target);
        var changes = restore.ExecuteNonQuery();
        Console.WriteLine($"undid {target}: {Count(changes)} chimneys are back");
    }

    public static void Run(SqliteConnection db, string rulesFile, bool dryRun)
    {
        var rules = LoadRules(rulesFile);
        if (rules.Count == 0)
        {
            Console.WriteLine($"No rules in {rulesFile}: nothing to tidy.");
            return;
        }
        Console.WriteLine($"registry tidy{(dryRun ? " --dry-run" : "")}  ({rulesFile})");
        var ids = PrintPlan(db, PlanTidy(db, rules));
        if (dryRun)
        {
            Console.WriteLine("dry run: nothing was changed");
            return;
        }
        ApplyTidy(db, ids);
    }
}
