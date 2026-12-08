namespace XmasTown.Delivery;

public class DeliveryLedger
{
    private readonly DateOnly _night;
    private readonly List<string> _lines = new List<string>();

    public DeliveryLedger(DateOnly night)
    {
        _night = night;
    }

    public IReadOnlyList<string> Lines
    {
        get { return _lines.AsReadOnly(); }
    }

    public void Record(Gift gift, string code)
    {
        if (code == null)
        {
            return;
        }
        _lines.Add(_night.ToString("yyyy-MM-dd") + ";" + gift.Id + ";" + code);
    }

    public string FindLastCode(string giftId)
    {
        string last = null;
        foreach (var line in _lines)
        {
            var parts = line.Split(';');
            if (parts[1] == giftId)
            {
                last = parts[2];
            }
        }
        return last;
    }

    public IDictionary<string, int> CountByCode()
    {
        var counts = new SortedDictionary<string, int>(StringComparer.Ordinal);
        foreach (var line in _lines)
        {
            var code = line.Split(';')[2];
            if (counts.ContainsKey(code))
            {
                counts[code] = counts[code] + 1;
            }
            else
            {
                counts[code] = 1;
            }
        }
        return counts;
    }
}
