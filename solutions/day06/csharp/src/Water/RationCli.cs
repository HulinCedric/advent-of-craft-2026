using System.Globalization;

static class RationCli
{
    public static int Run(string[] args, TextWriter output)
    {
        output.NewLine = "\n";
        if (args.Length != 2)
            return Fail(output, "usage: ration <elf name> <workshop stock in litres>");

        var elf = Rows("elves.csv")
            .Select(c => new Elf(c[0], c[1], Enum.Parse<Role>(c[2], true), Enum.Parse<Shift>(c[3], true)))
            .FirstOrDefault(e => e.Name.Equals(args[0], StringComparison.OrdinalIgnoreCase));
        if (elf is null)
            return Fail(output, $"unknown elf {args[0]}");

        var workshop = Rows("workshops.csv")
            .Select(c => new Workshop(c[0], Enum.Parse<WorkshopKind>(c[1], true), int.Parse(c[2])))
            .First(w => w.Name == elf.Workshop);
        if (!int.TryParse(args[1], NumberStyles.AllowLeadingSign, CultureInfo.InvariantCulture, out var stock))
            return Fail(output, $"For input string: \"{args[1]}\"");

        try
        {
            var tank = new Tank(workshop.CapacityLitres, stock);
            var ration = RationCalculator.DailyRationLitres(elf, workshop, tank);
            output.WriteLine(ration.ToString("F1", CultureInfo.InvariantCulture));
            return 0;
        }
        catch (ArgumentException error)
        {
            return Fail(output, error.Message);
        }
    }

    static IEnumerable<string[]> Rows(string file) =>
        File.ReadLines(Path.Combine(AppContext.BaseDirectory, "data", file)).Skip(1).Select(line => line.Split(','));

    static int Fail(TextWriter output, string message)
    {
        output.WriteLine($"ERROR: {message}");
        return 1;
    }
}
