package town.intake;

import town.history.IncidentBook;
import town.history.Level;
import town.registry.StationRegistry;

public final class Receiver {
    private final ContactLog contacts;
    private final IncidentBook book;

    public Receiver(IncidentBook book, StationRegistry registry) {
        this.book = book;
        this.contacts = new ContactLog(registry);
    }

    public void receive(Signal signal) {
        var station = signal.station();
        switch (signal.kind()) {
            case WATCH -> {
                if (contacts.record(signal)) book.report(station, Level.YELLOW, signal.at());
            }
            case TRIP -> {
                contacts.reset(station);
                book.report(station, Level.RED, signal.at());
            }
            case CLEAR -> {
                contacts.reset(station);
                book.close(station, signal.at());
            }
        }
    }
}
