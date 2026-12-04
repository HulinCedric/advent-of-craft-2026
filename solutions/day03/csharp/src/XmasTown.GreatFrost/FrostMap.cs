namespace XmasTown.GreatFrost;

/// <summary>
/// The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
/// </summary>
/// <remarks>
/// The survey comes in one row per line: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
/// and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
/// </remarks>
public static class FrostMap
{
    private const char Crack = 'X';

    private static readonly (int Dy, int Dx)[] Neighbours =
    [
        (-1, -1), (-1, 0), (-1, 1),
        (0, -1), (0, 1),
        (1, -1), (1, 0), (1, 1),
    ];

    public static string Render(char[][] frost) =>
        string.Join('\n', Enumerable.Range(0, frost.Length).Select(y => RenderRow(frost, y)));

    private static string RenderRow(char[][] frost, int y) =>
        string.Concat(Enumerable.Range(0, frost[y].Length).Select(x => RenderBlock(frost, y, x)));

    private static string RenderBlock(char[][] frost, int y, int x)
    {
        if (IsCracked(frost, y, x))
        {
            return Crack.ToString();
        }
        return CracksAround(frost, y, x).ToString();
    }

    private static int CracksAround(char[][] frost, int y, int x) =>
        Neighbours.Count(step => IsCracked(frost, y + step.Dy, x + step.Dx));

    private static bool IsCracked(char[][] frost, int y, int x) =>
        IsOnTheMap(frost, y, x) && frost[y][x] == Crack;

    private static bool IsOnTheMap(char[][] frost, int y, int x) =>
        y >= 0 && y < frost.Length && x >= 0 && x < frost[y].Length;
}
