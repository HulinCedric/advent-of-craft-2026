using Town.History;
using Town.Registry;

namespace Town.Intake;

public sealed class Receiver(IncidentBook book, StationRegistry registry)
{
    private readonly ContactLog _contacts = new(registry);

    public void Receive(Signal signal)
    {
        var station = signal.Station;
        switch (signal.Kind)
        {
            case Kind.Watch:
                if (_contacts.Record(signal)) book.Report(station, Level.Yellow, signal.At);
                break;
            case Kind.Trip:
                _contacts.Reset(station);
                book.Report(station, Level.Red, signal.At);
                break;
            case Kind.Clear:
                _contacts.Reset(station);
                book.Close(station, signal.At);
                break;
        }
    }
}
