namespace Town.Rota;

internal sealed record RotaLine(TimeOnly From, TimeOnly To, string Clerk)
{
    internal bool Covers(TimeOnly time)
    {
        if (From < To) return time >= From && time < To;
        return time >= From || time < To;
    }
}
