namespace Town.Desk;

public sealed record Frame(DateTimeOffset PaintedAt, IReadOnlyList<Tile> Tiles)
{
    internal static Frame Blank() => new(DateTimeOffset.MinValue, []);
}
