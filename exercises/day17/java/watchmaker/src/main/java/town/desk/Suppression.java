package town.desk;

import java.time.Instant;
import town.history.Alarm;
import town.history.IncidentBook;
import town.history.Level;
import town.maintenance.PermitOffice;
import town.registry.Topology;

public final class Suppression {
    private final PermitOffice permits;
    private final Topology topology;
    private final IncidentBook book;

    public Suppression(PermitOffice permits, Topology topology, IncidentBook book) {
        this.permits = permits;
        this.topology = topology;
        this.book = book;
    }

    boolean hides(Alarm alarm, Instant at) {
        if (alarm.level() == Level.RED) return false;
        if (permits.covers(alarm.station(), at)) return true;
        return topology.supplierOf(alarm.station())
                .flatMap(book::open)
                .map(supplier -> supplier.level() == Level.RED)
                .orElse(false);
    }
}
