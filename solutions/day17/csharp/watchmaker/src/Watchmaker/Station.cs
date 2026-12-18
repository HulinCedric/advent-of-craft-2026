namespace Town;

public enum Station
{
    Pumps, Mill, Foundry, Sleigh, Reservoir
}

public static class Stations
{
    public static Station Named(string name)
    {
        foreach (var station in Enum.GetValues<Station>())
        {
            if (station.Label() == name) return station;
        }
        throw new ArgumentException($"No station named {name}");
    }

    public static string Label(this Station station) => station.ToString().ToUpperInvariant();
}
