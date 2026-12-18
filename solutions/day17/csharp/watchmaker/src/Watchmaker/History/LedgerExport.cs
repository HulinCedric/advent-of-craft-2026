namespace Town.History;

public static class LedgerExport
{
    public static void Write(IEnumerable<Alarm> ledger, TextWriter output)
    {
        output.WriteLine("station,opened,level,red_since,signed,signed_until,closed");
        foreach (var alarm in ledger)
        {
            output.WriteLine(string.Join(",",
                alarm.Station.Label(),
                alarm.OpenedAt.Iso(),
                alarm.Level.ToString().ToUpperInvariant(),
                alarm.RedSince?.Iso() ?? "",
                alarm.Signature?.At.Iso() ?? "",
                alarm.Signature?.Until.Iso() ?? "",
                alarm.ClosedAt?.Iso() ?? ""));
        }
    }
}
