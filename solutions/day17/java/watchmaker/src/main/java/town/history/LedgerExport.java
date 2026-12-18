package town.history;

import java.io.PrintStream;
import java.util.List;

public final class LedgerExport {
    private LedgerExport() {}

    public static void write(List<Alarm> ledger, PrintStream out) {
        out.println("station,opened,level,red_since,signed,signed_until,closed");
        for (Alarm alarm : ledger) {
            out.println(String.join(",",
                    alarm.station().name(),
                    alarm.openedAt().toString(),
                    alarm.level().name(),
                    alarm.redSince().map(Object::toString).orElse(""),
                    alarm.signature().map(s -> s.at().toString()).orElse(""),
                    alarm.signature().map(s -> s.until().toString()).orElse(""),
                    alarm.closedAt().map(Object::toString).orElse("")));
        }
    }
}
