package xmastown.delivery;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.fail;

class DeliveryNightTest {

    private static final Path FOLDER = Path.of("src/test/java/xmastown/delivery");
    private static final Path APPROVED = FOLDER.resolve("DeliveryNightTest.approved.txt");
    private static final Path RECEIVED = FOLDER.resolve("DeliveryNightTest.received.txt");

    private static final int[] WEIGHTS = {0, 600, 999, 1000, 1200, 30000, 30001};
    private static final int[] DISTANCES = {120, 499, 500, 501, 4200};
    private static final boolean[][] WATERS = {{false, false}, {true, false}, {false, true}, {true, true}};

    @Test
    void pins_the_deliveries_of_the_night() throws IOException {
        var ledger = new DeliveryLedger(LocalDate.of(2026, 12, 24));
        var planner = new DeliveryPlanner(ledger);
        var report = new StringBuilder();
        var number = 0;

        for (boolean digital : new boolean[]{false, true}) {
            for (int weight : WEIGHTS) {
                for (Destination destination : destinations()) {
                    var gift = new Gift("G%03d".formatted(++number), "Gift", weight, digital);
                    var before = ledger.lines().size();
                    planner.chooseDeliveryMethod(gift, destination);
                    var codes = ledger.lines().subList(before, ledger.lines().size()).stream()
                            .map(line -> line.split(";")[2])
                            .collect(Collectors.joining(","));
                    report.append(gift.id()).append(" digital=").append(capitalized(digital))
                            .append(" weight=").append(weight)
                            .append(" -> ").append(describe(destination))
                            .append(" : ").append(codes).append('\n');
                }
            }
        }
        report.append(ledger.countByCode().entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(", "))).append('\n');

        verify(report.toString());
    }

    private static List<Destination> destinations() {
        var destinations = new ArrayList<Destination>();
        destinations.add(null);
        for (int distance : DISTANCES) {
            for (boolean[] water : WATERS) {
                destinations.add(new Destination("City", distance, water[0], water[1]));
            }
        }
        return destinations;
    }

    private static String describe(Destination destination) {
        if (destination == null) {
            return "nowhere";
        }
        return destination.distanceKm() + "km sea=" + capitalized(destination.crossesSea())
                + " ocean=" + capitalized(destination.crossesOcean());
    }

    private static String capitalized(boolean value) {
        return value ? "True" : "False";
    }

    private static void verify(String received) throws IOException {
        var approved = Files.exists(APPROVED) ? Files.readString(APPROVED, StandardCharsets.UTF_8) : "";
        if (!approved.equals(received)) {
            Files.writeString(RECEIVED, received, StandardCharsets.UTF_8);
            fail("The night changed: compare " + RECEIVED + " with " + APPROVED);
        }
        Files.deleteIfExists(RECEIVED);
    }
}
