using Town.History;
using Town.Maintenance;
using Town.Registry;

namespace Town.Desk;

public sealed class Suppression(PermitOffice permits, Topology topology, IncidentBook book)
{
    internal bool Hides(Alarm alarm, DateTimeOffset at)
    {
        if (alarm.Level == Level.Red) return false;
        if (permits.Covers(alarm.Station, at)) return true;
        return topology.SupplierOf(alarm.Station) is { } supplier && book.Open(supplier)?.Level == Level.Red;
    }
}
