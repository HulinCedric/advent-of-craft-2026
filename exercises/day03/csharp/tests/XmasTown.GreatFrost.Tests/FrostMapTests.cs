using static XmasTown.GreatFrost.FrostMap;

namespace XmasTown.GreatFrost.Tests;

// The frost map of the Great Frost
public class FrostMapTests
{
    private static string Map(params string[] rows) => string.Join('\n', rows);

    [Fact]
    public void CountsTheCracksAmongTheEightNeighboursOfEachBlock()
    {
        char[][] frost =
        [
            ['.', 'X', '.', '.'],
            ['.', '.', '.', 'X'],
            ['X', '.', '.', '.'],
        ];

        Assert.Equal(Map(
            "1X21",
            "222X",
            "X111"), Render(frost));
    }

    [Fact]
    public void AFrostWithoutCracksIsAllZeros()
    {
        char[][] frost =
        [
            ['.', '.', '.'],
            ['.', '.', '.'],
        ];

        Assert.Equal(Map(
            "000",
            "000"), Render(frost));
    }

    [Fact]
    public void ASingleBlockOfFrostHasNoNeighbours()
    {
        Assert.Equal("0", Render([['.']]));
    }

    // The edge of the Great Frost is not straight
    [Fact]
    public void RowsCanHaveDifferentLengths()
    {
        char[][] frost =
        [
            ['.', 'X', '.'],
            ['X'],
            ['.', '.'],
        ];

        Assert.Equal(Map(
            "2X1",
            "X",
            "11"), Render(frost));
    }

    [Fact]
    public void AnEmptySurveyGivesAnEmptyMap()
    {
        Assert.Empty(Render([]));
    }
}
