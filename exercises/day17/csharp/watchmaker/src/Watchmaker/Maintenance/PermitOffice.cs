namespace Town.Maintenance;

public sealed class PermitOffice(TimeSpan length)
{
    private readonly Dictionary<Station, Permit> _permits = new();

    public void Issue(Station station, DateTimeOffset at) => _permits[station] = new Permit(station, at, at + length);

    public void Withdraw(Station station) => _permits.Remove(station);

    public bool Covers(Station station, DateTimeOffset at) =>
        _permits.TryGetValue(station, out var permit) && permit.Valid(at);
}
