using Town.History;

namespace Town.Desk;

public sealed record Tile(Station Station, Level Level, string Recipient)
{
    public string Label => $"{Level.ToString().ToUpperInvariant()}@{Recipient}";
}
