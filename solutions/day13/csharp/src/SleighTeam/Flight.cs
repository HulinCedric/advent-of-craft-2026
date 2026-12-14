namespace ChristmasTown.SleighTeam;

public record Flight(DateTime Start, DateTime End)
{
    public TimeSpan TimeWithin(DateTime from, DateTime to)
    {
        var overlapStart = Start > from ? Start : from;
        var overlapEnd = End < to ? End : to;
        return overlapEnd > overlapStart ? overlapEnd - overlapStart : TimeSpan.Zero;
    }
}
