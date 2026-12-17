using Microsoft.Data.Sqlite;
using static ChristmasTown.Registry.RegistryDb;

namespace ChristmasTown.Registry;

public static class Seed
{
    public static void WriteChimneys(SqliteConnection db, IEnumerable<ChimneyRow> chimneys)
    {
        db.Exec(ChimneySchema);
        using var transaction = db.BeginTransaction();
        using var insert = db.CreateCommand();
        insert.CommandText =
            "INSERT INTO chimney (id, address, flue, status, surveyed_in) VALUES ($id, $address, $flue, $status, $surveyedIn)";
        var id = insert.Parameters.Add("$id", SqliteType.Integer);
        var address = insert.Parameters.Add("$address", SqliteType.Text);
        var flue = insert.Parameters.Add("$flue", SqliteType.Text);
        var status = insert.Parameters.Add("$status", SqliteType.Text);
        var surveyedIn = insert.Parameters.Add("$surveyedIn", SqliteType.Integer);
        insert.Prepare();
        foreach (var c in chimneys)
        {
            id.Value = c.Id;
            address.Value = c.Address;
            flue.Value = c.Flue;
            status.Value = c.Status;
            surveyedIn.Value = c.SurveyedIn;
            insert.ExecuteNonQuery();
        }
        transaction.Commit();
    }

    public static void Run()
    {
        Directory.CreateDirectory(DataDir());
        File.Delete(RegistryFile());
        File.Delete(RoutesFile());

        var world = World.Build();

        using (var registry = Connect(RegistryFile()))
        {
            WriteChimneys(registry, world.Chimneys);
        }

        using (var routes = Connect(RoutesFile()))
        {
            routes.Exec(
                "CREATE TABLE stop (route TEXT NOT NULL, seq INTEGER NOT NULL, address TEXT NOT NULL, flue TEXT NOT NULL)");
            using var transaction = routes.BeginTransaction();
            using var insert = routes.CreateCommand();
            insert.CommandText = "INSERT INTO stop (route, seq, address, flue) VALUES ($route, $seq, $address, $flue)";
            var route = insert.Parameters.Add("$route", SqliteType.Text);
            var seq = insert.Parameters.Add("$seq", SqliteType.Integer);
            var address = insert.Parameters.Add("$address", SqliteType.Text);
            var flue = insert.Parameters.Add("$flue", SqliteType.Text);
            insert.Prepare();
            foreach (var s in world.Stops)
            {
                route.Value = s.Route;
                seq.Value = s.Seq;
                address.Value = s.Address;
                flue.Value = s.Flue;
                insert.ExecuteNonQuery();
            }
            transaction.Commit();
        }

        Console.WriteLine($"Registry restored: {Count(world.Chimneys.Count)} chimneys in {RegistryFile()}");
        Console.WriteLine($"Tonight's routes: {Count(world.Stops.Count)} roof stops in {RoutesFile()}");
    }
}
