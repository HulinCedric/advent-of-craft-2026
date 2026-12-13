using System.Text;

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
    public static string Render(char[][] frost)
    {
        var map = new StringBuilder();
        for (var y = 0; y < frost.Length; y++)
        {
            for (var x = 0; x < frost[y].Length; x++)
            {
                map.Append(DetermineRefreezing(frost, y, x));
            }

            if (y < frost.Length - 1)
            {
                map.Append('\n');
            }
        }

        return map.ToString();
    }

    private static char? DetermineRefreezing(char[][] frost, int y, int x)
    {
        if (frost[y][x] == 'X')
        {
            return 'X';
        }

        if (frost[y][x] == '.')
        {
            return (char)('0' + CrackedNeighbours(frost, y, x));
        }

        return null;
    }

    private static int CrackedNeighbours(char[][] frost, int y, int x)
    {
        var cracks = 0;
        for (var dy = -1; dy <= 1; dy++)
        {
            for (var dx = -1; dx <= 1; dx++)
            {
                cracks += CountCrack(frost, y, x, dy, dx);
            }
        }

        return cracks;
    }

    private static int CountCrack(char[][] frost, int y, int x, int dy, int dx)
    {
        var ny = y + dy;
        var nx = x + dx;

        if (ny < 0 || ny >= frost.Length) return 0;

        if (nx < 0 || nx >= frost[ny].Length) return 0;

        if (frost[ny][nx] != 'X') return 0;

        return 1;
    }
}