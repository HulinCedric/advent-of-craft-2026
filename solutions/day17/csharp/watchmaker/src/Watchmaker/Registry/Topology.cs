namespace Town.Registry;

public sealed class Topology
{
    private readonly Dictionary<Station, Station> _suppliers = new();

    public Topology(StationRegistry registry)
    {
        foreach (var profile in registry.All())
        {
            if (profile.Feeds is { } customer) _suppliers[customer] = profile.Station;
        }
    }

    public Station? SupplierOf(Station station) => _suppliers.TryGetValue(station, out var supplier) ? supplier : null;
}
