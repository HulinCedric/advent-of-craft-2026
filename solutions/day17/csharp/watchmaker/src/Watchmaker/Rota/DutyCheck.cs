namespace Town.Rota;

public sealed class DutyCheck(Rota rota)
{
    private readonly List<string> _remarks = [];

    public void SignedIn(DateTimeOffset at, string clerk)
    {
        if (rota.PlannedAt(at) is { } planned && planned != clerk)
        {
            _remarks.Add($"{at.Iso()} {clerk} took the desk, rota says {planned}");
        }
    }

    public void LeftDesk(DateTimeOffset at)
    {
        if (rota.PlannedAt(at) is { } planned) _remarks.Add($"{at.Iso()} desk empty, rota says {planned}");
    }

    public IReadOnlyList<string> Remarks => _remarks.ToList();
}
