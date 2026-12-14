using Microsoft.Extensions.Time.Testing;

namespace ChristmasTown.SleighTeam.Tests;

internal static class Clock
{
    public static readonly DateTime Now = new(2026, 12, 13, 18, 0, 0);

    public static FakeTimeProvider AtNow() => new(new DateTimeOffset(Now, TimeSpan.Zero));
}
