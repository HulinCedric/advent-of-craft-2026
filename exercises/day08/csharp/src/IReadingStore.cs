namespace ChristmasTown.LeakAlerts;

public interface IReadingStore
{
    IReadOnlyList<Reading> AllReadings();
}
