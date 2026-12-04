namespace ChristmasTown.Quota;

public static class WorkshopQuota
{
    public static IReadOnlyList<string> WorkshopsUnderQuota(IReadOnlyList<Adjustment> adjustments)
    {
        var under = new List<string>();
        foreach (var a in adjustments)
            if (a.Units < 50) under.Add(a.Workshop);
        return under;
    }
}
