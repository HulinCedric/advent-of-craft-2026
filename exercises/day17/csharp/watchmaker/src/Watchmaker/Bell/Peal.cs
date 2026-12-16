namespace Town.Bell;

public sealed record Peal(string Tower, string Pattern, int Rounds)
{
    public string Score() => string.Join(" ", Enumerable.Repeat(Pattern, Rounds));
}
