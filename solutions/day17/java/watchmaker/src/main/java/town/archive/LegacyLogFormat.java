package town.archive;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import town.registry.StationRegistry;

public final class LegacyLogFormat {
    private static final DateTimeFormatter NOTEBOOK = DateTimeFormatter.ofPattern("dd/MM/yy");
    private final StationRegistry registry;
    private final int century;

    public LegacyLogFormat(StationRegistry registry, int century) {
        this.registry = registry;
        this.century = century;
    }

    public String convert(List<String> notebook, String station, String observation) {
        LocalDate day = null;
        var events = new ArrayList<String>();
        for (String line : notebook) {
            String[] cells = line.strip().split("\\s+");
            if (cells.length < 3) throw new IllegalArgumentException("Unreadable notebook line: " + line);
            day = date(cells[0]);
            events.add(cells[1] + " " + command(cells[2], cells.length > 3 ? cells[3] : ""));
        }
        if (day == null) throw new IllegalArgumentException("Empty notebook page");
        return day + " | " + station + " | " + String.join(", ", events) + " | " + observation;
    }

    private LocalDate date(String cell) {
        var parsed = LocalDate.parse(cell, NOTEBOOK);
        return parsed.withYear(century * 100 + parsed.getYear() % 100);
    }

    private String command(String code, String operand) {
        return switch (code) {
            case "IN" -> "SHIFT " + operand;
            case "OUT" -> "OFF";
            case "SIG" -> "ACK " + station(operand);
            case "PERMIT" -> "WORK " + station(operand);
            case "DONE" -> "END " + station(operand);
            default -> wire(code);
        };
    }

    private String wire(String code) {
        String[] parts = code.split("-");
        if (parts.length != 2) throw new IllegalArgumentException("Unknown notebook code " + code);
        var kind = switch (parts[1]) {
            case "W" -> "WATCH";
            case "T" -> "TRIP";
            case "C" -> "CLEAR";
            default -> throw new IllegalArgumentException("Unknown signal " + parts[1]);
        };
        return kind + " " + station(parts[0]);
    }

    private String station(String code) {
        return registry.byCode(code).map(Enum::name)
                .orElseThrow(() -> new IllegalArgumentException("Unknown station code " + code));
    }
}
