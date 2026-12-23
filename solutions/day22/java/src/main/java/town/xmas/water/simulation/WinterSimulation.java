package town.xmas.water.simulation;

import town.xmas.water.Consumer;
import town.xmas.water.Need;

import java.util.Locale;
import java.util.Random;

/**
 * Alberon's telemetry. Replays tonight, then a whole winter of nights, and reports.
 * Usage: mvn -q compile exec:java [-Dexec.args="10000"]
 */
public final class WinterSimulation {

    public static void main(String[] args) {
        int nights = args.length > 0 ? Integer.parseInt(args[0]) : 10_000;
        tonight();
        winter(nights);
    }

    private static void tonight() {
        var report = NightReport.of(Nights.tonight());
        var network = report.network();
        System.out.println();
        System.out.println("  CHRISTMAS TOWN  |  WATER NETWORK  |  night of 22 December");
        System.out.println("  =============================================================");
        System.out.printf("  %-46s %,11d L%n", "FROST RESERVOIR", network.reservoirLitres());
        System.out.println("  -------------------------------------------------------------");
        for (var consumer : Consumer.values()) {
            var proposal = report.proposals().stream().filter(p -> p.consumer() == consumer).findFirst().orElseThrow();
            int delivered = report.result().delivered(consumer);
            System.out.printf("  %-16s %-14s %,8d / %,6d L   %s%n",
                    consumer.label(),
                    "(" + proposal.priority().name().toLowerCase(Locale.ROOT) + ")",
                    delivered, proposal.requestedLitres(),
                    status(consumer, delivered, proposal.requestedLitres()));
        }
        System.out.println("  -------------------------------------------------------------");
        System.out.printf("  %-46s %,11d L%n", "Left in the reservoir", report.result().remainingLitres());
        System.out.println();
    }

    private static String status(Consumer consumer, int delivered, int requested) {
        if (delivered >= requested) {
            return "[ ok ]";
        }
        return consumer.need() == Need.ESSENTIAL ? "[DRY!]" : "[ low ]";
    }

    private static void winter(int nights) {
        var random = new Random(Nights.WINTER_SEED);
        int held = 0, shortages = 0, priorityViolations = 0, selfPriorities = 0, unexplained = 0;
        long unaccountedLitres = 0;

        for (int i = 0; i < nights; i++) {
            var report = NightReport.of(Nights.random(random));
            if (report.held()) held++;
            if (report.essentialShortage()) shortages++;
            if (report.discretionaryServedDuringShortage()) priorityViolations++;
            if (report.aiDecidedForOthers()) selfPriorities++;
            if (report.unaccountedLitres() != 0) {
                unexplained++;
                unaccountedLitres += Math.abs(report.unaccountedLitres());
            }
        }

        System.out.println("  WINTER SIMULATION");
        System.out.println("  -------------------------------------------------------------");
        line("Simulated nights", nights);
        line("Nights the Water Agreement held", held);
        line("Nights with essential needs short", shortages);
        line("Discretionary served before essentials", priorityViolations);
        line("Deliveries changed by the AI's own priority", selfPriorities);
        line("Nights with unaccounted water", unexplained);
        line("Litres unaccounted for", unaccountedLitres);
        System.out.println("  -------------------------------------------------------------");

        if (held == nights) {
            restored();
        } else {
            System.out.printf("  %-46s %13s%n", "Water network", "UNSTABLE");
            System.out.println();
        }
    }

    private static void line(String label, long value) {
        System.out.printf("  %-46s %,13d%n", label, value);
    }

    private static void restored() {
        System.out.println("  Every litre accounted for.");
        System.out.println();
        System.out.println("  ~~~  WATER NETWORK RESTORED  ~~~");
        System.out.println();
        System.out.println("  \"I went down to the square this morning.");
        System.out.println("   Someone had turned the fountain back on.");
        System.out.println("   I'd forgotten what it sounded like.\"");
        System.out.println("                                          Alberon");
        System.out.println();
    }
}
