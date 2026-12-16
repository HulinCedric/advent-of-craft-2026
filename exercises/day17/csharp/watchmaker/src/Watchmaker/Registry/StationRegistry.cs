namespace Town.Registry;

public sealed class StationRegistry
{
    private const string File = "stations.tsv";
    private readonly IReadOnlyDictionary<Station, StationProfile> _profiles;

    private StationRegistry(IReadOnlyDictionary<Station, StationProfile> profiles) => _profiles = profiles;

    public static StationRegistry Load()
    {
        var text = Resources.Read(File) ?? throw new InvalidOperationException($"Missing {File} in the resources");
        var found = new Dictionary<Station, StationProfile>();
        foreach (var line in Resources.Lines(text))
        {
            if (string.IsNullOrWhiteSpace(line) || line.StartsWith('#')) continue;
            var profile = Parse(line);
            found[profile.Station] = profile;
        }
        var profiles = new Dictionary<Station, StationProfile>();
        foreach (var station in Enum.GetValues<Station>())
        {
            profiles[station] = found.TryGetValue(station, out var profile)
                ? profile
                : throw new InvalidOperationException($"No profile for {station.Label()}");
        }
        return new StationRegistry(profiles);
    }

    private static StationProfile Parse(string line)
    {
        var cells = line.Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries);
        if (cells.Length != 7) throw new InvalidOperationException($"Expected 7 columns: {line}");
        return new StationProfile(
            Stations.Named(cells[0]),
            TimeSpan.FromSeconds(long.Parse(cells[1])),
            cells[2] == "-" ? null : TimeSpan.FromSeconds(long.Parse(cells[2])),
            cells[3] == "-" ? null : Stations.Named(cells[3]),
            cells[4],
            cells[5],
            int.Parse(cells[6]));
    }

    public StationProfile Profile(Station station) => _profiles[station];

    public IEnumerable<StationProfile> All() => _profiles.Values;

    public Station? ByCode(string code) =>
        _profiles.Values.Where(profile => profile.Code == code).Select(profile => (Station?)profile.Station).FirstOrDefault();
}
