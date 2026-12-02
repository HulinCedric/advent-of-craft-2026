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
                if (frost[y][x] == 'X')
                {
                    map.Append('X');
                }
                else
                {
                    var cracks = 0;
                    for (var dy = -1; dy <= 1; dy++)
                    {
                        for (var dx = -1; dx <= 1; dx++)
                        {
                            if (dy != 0 || dx != 0)
                            {
                                var ny = y + dy;
                                var nx = x + dx;
                                if (ny >= 0 && ny < frost.Length)
                                {
                                    if (nx >= 0 && nx < frost[ny].Length)
                                    {
                                        if (frost[ny][nx] == 'X')
                                        {
                                            cracks++;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    map.Append((char)('0' + cracks));
                }
            }
            if (y < frost.Length - 1)
            {
                map.Append('\n');
            }
        }
        return map.ToString();
    }
}
