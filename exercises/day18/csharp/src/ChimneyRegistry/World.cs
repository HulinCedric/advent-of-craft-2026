// The world as it is tonight: every house, every flue on its roof, and the registry rows that describe them.
// Deterministic on purpose: the same seed always gives the same world, so the registry can be rebuilt exactly.
namespace ChristmasTown.Registry;

public record ChimneyRow(long Id, string Address, string Flue, string Status, long SurveyedIn);

public record RoofStop(string Route, long Seq, string Address, string Flue);

public record World(IReadOnlyList<ChimneyRow> Chimneys, IReadOnlyList<RoofStop> Stops)
{
    public const uint Seed = 20261224;
    public const int Houses = 200_000;

    private static readonly string[] Cities =
    [
        "Bergen", "Lyon", "Quebec", "Krakow", "Porto", "Tromso", "Ghent", "Salzburg", "Tallinn", "Cork",
    ];

    private static readonly string[] Streets =
    [
        "Elm Street", "Fjord Lane", "Rue des Lilas", "Maple Avenue", "Birch Road", "Harbour Way", "Mill Street",
        "Church Lane", "Station Road", "Orchard Close", "Pine Hill", "Rue du Four", "Market Square", "Bridge Street",
        "Linden Allee", "Holly Row", "Kings Road", "Snow Lane", "Cedar Court", "Willow Walk", "High Street",
        "Lantern Alley", "Rue de la Gare", "Fir Crescent", "Brook Street", "Chapel Row", "Garden Terrace",
        "Bell Street", "North Road", "Quay Street", "Ivy Lane", "Hazel Drive", "Spruce Way", "Rue Haute",
        "Castle Hill", "Frost Avenue", "Candle Street", "Reindeer Road", "Sleigh Bell Lane", "Mistletoe Close",
    ];

    private static readonly string[] Flues = ["A", "B", "C"];

    // mulberry32: small, fast and identical in every stack (32-bit integer arithmetic).
    private static Func<double> Mulberry32(uint seed)
    {
        var a = seed;
        return () =>
        {
            unchecked
            {
                a += 0x6D2B79F5;
                var t = a;
                t = (t ^ (t >> 15)) * (t | 1);
                t ^= t + (t ^ (t >> 7)) * (t | 61);
                return (t ^ (t >> 14)) / 4294967296.0;
            }
        };
    }

    public static World Build()
    {
        var random = Mulberry32(Seed);
        var chimneys = new List<ChimneyRow>();
        var doubleImport = new List<ChimneyRow>();
        var stops = new List<RoofStop>();
        var seqByRoute = new Dictionary<string, long>();

        for (var house = 0; house < Houses; house++)
        {
            var city = Cities[house % Cities.Length];
            var street = Streets[house / Cities.Length % Streets.Length];
            var number = house / (Cities.Length * Streets.Length) + 1;
            var address = $"{number} {street}, {city}";

            var r = random();
            var flueCount = r < 0.008 ? 2 : r < 0.01 ? 3 : 1;

            for (var f = 0; f < flueCount; f++)
            {
                var flue = Flues[f];
                var status = random() < 0.2 ? "BRICKED" : "ACTIVE";
                var surveyedIn = 1990 + (long)Math.Floor(random() * 35);
                chimneys.Add(new ChimneyRow(chimneys.Count + 1, address, flue, status, surveyedIn));

                if (random() < 0.006)
                {
                    doubleImport.Add(new ChimneyRow(0, address, flue, status, 2009));
                }

                var seq = seqByRoute.GetValueOrDefault(city) + 1;
                seqByRoute[city] = seq;
                stops.Add(new RoofStop(city, seq, address, flue));
            }
        }

        foreach (var row in doubleImport)
        {
            chimneys.Add(row with { Id = chimneys.Count + 1 });
        }

        return new World(chimneys, stops);
    }
}
