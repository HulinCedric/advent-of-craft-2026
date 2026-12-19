// The Chimney Registry command line, run from the folder that holds tidy-rules.sql:
//   dotnet run --project src/ChimneyRegistry -- seed                                rebuild last night's registry and tonight's routes in data/
//   dotnet run --project src/ChimneyRegistry -- tidy [--dry-run] [--rules <file>]   apply the rules of tidy-rules.sql
//   dotnet run --project src/ChimneyRegistry -- undo [<run>]                        bring back the rows of one tidy run (default: the latest)
//   dotnet run --project src/ChimneyRegistry -- verify [--restore-check]            replay tonight's sleigh routes
using ChristmasTown.Registry;

static string? Option(string[] args, string name)
{
    var i = Array.IndexOf(args, name);
    return i >= 0 && i + 1 < args.Length ? args[i + 1] : null;
}

static int RunCommand(string[] args)
{
    var command = args.FirstOrDefault();
    var rest = args.Skip(1).ToArray();
    switch (command)
    {
        case "seed":
            Seed.Run();
            return 0;
        case "tidy":
            using (var db = RegistryDb.OpenRegistry())
            {
                Tidy.Run(db, Option(rest, "--rules") ?? "tidy-rules.sql", rest.Contains("--dry-run"));
            }
            return 0;
        case "undo":
            using (var db = RegistryDb.OpenRegistry())
            {
                Tidy.Undo(db, rest.FirstOrDefault());
            }
            return 0;
        case "verify":
            bool routesOk;
            using (var db = RegistryDb.OpenRegistry())
            {
                routesOk = Verify.ReplayRoutes(db);
            }
            var restorable = !rest.Contains("--restore-check") || Verify.RestoreCheck(RegistryDb.RegistryFile());
            return routesOk && restorable ? 0 : 1;
        default:
            Console.WriteLine(
                "usage: dotnet run --project src/ChimneyRegistry -- seed | tidy [--dry-run] [--rules <file>] | undo [<run>] | verify [--restore-check]");
            return command is null ? 0 : 1;
    }
}

try
{
    return RunCommand(args);
}
catch (Exception e)
{
    Console.Error.WriteLine(e.Message);
    return 1;
}
