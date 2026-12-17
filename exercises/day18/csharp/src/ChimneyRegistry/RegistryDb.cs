using System.Globalization;
using Microsoft.Data.Sqlite;

namespace ChristmasTown.Registry;

public static class RegistryDb
{
    public static string DataDir() =>
        Environment.GetEnvironmentVariable("REGISTRY_DATA") ?? Path.Combine(Directory.GetCurrentDirectory(), "data");

    public static string RegistryFile() => Path.Combine(DataDir(), "registry.db");

    public static string RoutesFile() => Path.Combine(DataDir(), "routes.db");

    public const string ChimneySchema = """
        CREATE TABLE chimney (
          id          INTEGER PRIMARY KEY,
          address     TEXT    NOT NULL,
          flue        TEXT    NOT NULL,
          status      TEXT    NOT NULL,
          surveyed_in INTEGER NOT NULL,
          deleted_at  TEXT
        );
        """;

    public static SqliteConnection Connect(string file)
    {
        var connection = new SqliteConnection(new SqliteConnectionStringBuilder
        {
            DataSource = file,
            Pooling = false,
        }.ToString());
        connection.Open();
        return connection;
    }

    public static SqliteConnection OpenRegistry()
    {
        if (!File.Exists(RegistryFile()))
        {
            throw new InvalidOperationException(
                $"No registry in {DataDir()}. Run \"dotnet run --project src/ChimneyRegistry -- seed\" first.");
        }
        return Connect(RegistryFile());
    }

    public static void Exec(this SqliteConnection db, string sql)
    {
        using var command = db.CreateCommand();
        command.CommandText = sql;
        command.ExecuteNonQuery();
    }

    public static long Scalar(this SqliteConnection db, string sql)
    {
        using var command = db.CreateCommand();
        command.CommandText = sql;
        var value = command.ExecuteScalar();
        return value is null or DBNull ? 0 : Convert.ToInt64(value, CultureInfo.InvariantCulture);
    }

    public static string Quote(string path) => $"'{path.Replace("'", "''")}'";

    public static string Count(long n) => n.ToString("N0", CultureInfo.InvariantCulture);
}
