package town;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import town.archive.Report;
import town.history.LedgerExport;

public final class Replay {
    public static void main(String[] args) throws IOException {
        var options = new ArrayList<>(List.of(args));
        boolean ledger = options.remove("--ledger");
        if (options.size() != 1) {
            throw new IllegalArgumentException("Use town.Replay <file> or \"<report>\", optionally with --ledger");
        }
        String source = options.getFirst();
        var lines = source.contains("|") ? List.of(source) : Files.readAllLines(Path.of(source));
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) continue;
            Report report = Report.parse(line);
            System.out.println(report.id() + "  " + report.station() + "  " + report.replay());
            if (ledger) LedgerExport.write(report.run().ledger(), System.out);
        }
    }
}
