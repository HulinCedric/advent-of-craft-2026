import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Draw {
    record Shelf(String name, int count) {}

    static final List<Shelf> NIGHT = List.of(
            new Shelf("ordinary", 2), new Shelf("combined", 1),
            new Shelf("boundary", 1), new Shelf("surprise", 1));

    public static void main(String[] args) throws IOException {
        if (args.length > 1) throw new IllegalArgumentException("Usage: java Draw.java [night number]");
        long night = args.length == 0 ? new Random().nextInt(1_000_000) : Long.parseLong(args[0]);
        Path file = Path.of("night-" + night + ".md");
        if (Files.exists(file)) {
            System.out.println("Night " + night + " is already drawn. Read " + file + ".");
            return;
        }
        var random = new Random(night);
        var page = new ArrayList<String>();
        page.add("# Night " + night);
        page.add("");
        page.add("Five nights from Alberon's cupboard, replayed on today's board. One at a time, in this order.");
        int number = 0;
        for (Shelf shelf : NIGHT) {
            var reports = new ArrayList<>(Files.readAllLines(Path.of("archives", shelf.name() + ".txt"))
                    .stream().filter(line -> !line.isBlank()).toList());
            Collections.shuffle(reports, random);
            for (String report : reports.subList(0, shelf.count())) {
                int board = report.lastIndexOf('|');
                page.add("");
                page.add("## " + ++number);
                page.add("");
                page.add("Logbook: `" + report.substring(0, board).strip() + "`");
                page.add("Board: `" + report.substring(board + 1).strip() + "`");
            }
        }
        Files.write(file, page);
        System.out.println("Night " + night + ". Read " + file + ".");
    }
}
