namespace ChristmasTown.LetterRoute;

internal sealed class Slips
{
    private readonly RunFolder _run;
    private readonly Catalog _catalog;

    public Slips(RunFolder run, Catalog catalog)
    {
        _run = run;
        _catalog = catalog;
    }

    public int Stamp(string child, string town, string gift, string workshop, TextWriter output, TextWriter error)
    {
        var toy = _catalog.Canonical(gift);
        var price = _catalog.Find(toy) is { } t ? t.Price + " snow-coins" : "price unknown";

        _run.Write(_run.Slips, Names.Key(child, town), $"""
            child={child}
            town={town}
            gift={toy}
            workshop={workshop}

            """);

        output.WriteLine($"Stamped: {toy} for {child} ({town}), built by {workshop}. {price}.");
        return 0;
    }
}
