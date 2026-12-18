package town.telegraph;

import town.history.Alarm;
import town.registry.Settings;
import town.registry.StationRegistry;

public final class Telegraph {
    private final boolean enabled;
    private final String line;
    private final StationRegistry registry;
    private final TicketPrinter printer = new TicketPrinter();

    public Telegraph(Settings settings, StationRegistry registry) {
        this.enabled = settings.flag("telegraph.enabled");
        this.line = settings.text("telegraph.line");
        this.registry = registry;
    }

    public void send(Alarm alarm) {
        if (!enabled) return;
        var code = registry.profile(alarm.station()).code();
        printer.print(new Ticket(line, code, alarm.level().name(), alarm.openedAt()));
    }

    public TicketPrinter printer() {
        return printer;
    }
}
