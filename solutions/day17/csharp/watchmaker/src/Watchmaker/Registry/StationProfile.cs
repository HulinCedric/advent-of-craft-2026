namespace Town.Registry;

public sealed record StationProfile(
    Station Station, TimeSpan Intake, TimeSpan? Hold, Station? Feeds, string Code, string Peal, int Since);
