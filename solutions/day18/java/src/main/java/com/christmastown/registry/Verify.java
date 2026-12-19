package com.christmastown.registry;

import static com.christmastown.registry.Database.count;
import static com.christmastown.registry.Database.quote;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

final class Verify {

    private record RouteResult(String route, long stops, long stuck) {
    }

    private Verify() {
    }

    // The sleigh lands on every roof of its route and checks each flue it sees against the registry.
    // A BRICKED flue is skipped. A flue the registry does not know is tried, and Santa gets stuck in it.
    static boolean replayRoutes(Connection db) throws SQLException {
        try (var st = db.createStatement()) {
            st.execute("ATTACH DATABASE " + quote(Database.routesFile()) + " AS routes");
            try {
                String known = "(SELECT address, flue FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)";

                var results = new ArrayList<RouteResult>();
                try (var rows = st.executeQuery("""
                        SELECT s.route AS route, COUNT(*) AS stops, SUM(k.address IS NULL) AS stuck
                          FROM routes.stop s LEFT JOIN %s k ON k.address = s.address AND k.flue = s.flue
                         GROUP BY s.route ORDER BY s.route""".formatted(known))) {
                    while (rows.next()) {
                        results.add(new RouteResult(rows.getString("route"), rows.getLong("stops"), rows.getLong("stuck")));
                    }
                }

                var examples = new ArrayList<String>();
                try (var rows = st.executeQuery("""
                        SELECT s.address AS address, s.flue AS flue
                          FROM routes.stop s LEFT JOIN %s k ON k.address = s.address AND k.flue = s.flue
                         WHERE k.address IS NULL ORDER BY s.route, s.seq LIMIT 5""".formatted(known))) {
                    while (rows.next()) {
                        examples.add("  stuck: " + rows.getString("address") + ": flue " + rows.getString("flue")
                                + " is on the roof, not in the registry");
                    }
                }

                long total = results.stream().mapToLong(RouteResult::stops).sum();
                System.out.println("Replaying tonight's routes (" + results.size() + " routes, " + count(total) + " roof stops)");
                for (RouteResult r : results) {
                    String verdict = r.stuck() == 0 ? "OK" : "STUCK in " + count(r.stuck()) + " chimneys";
                    System.out.printf("  route %-10s %8s stops   %s%n", r.route(), count(r.stops()), verdict);
                }
                examples.forEach(System.out::println);

                long duplicates;
                try (var rows = st.executeQuery("""
                        SELECT COALESCE(SUM(n - 1), 0) AS n FROM
                          (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue HAVING COUNT(*) > 1)""")) {
                    rows.next();
                    duplicates = rows.getLong("n");
                }
                System.out.println("duplicates left (same address + same flue): " + count(duplicates));

                return results.stream().allMatch(r -> r.stuck() == 0);
            } finally {
                st.execute("DETACH DATABASE routes");
            }
        }
    }

    // Last night's registry is rebuilt in memory and compared with this one, ignoring deleted_at.
    static boolean restoreCheck(Path registryPath) throws SQLException {
        long missing;
        long extra;
        try (Connection original = Database.inMemory()) {
            Seed.writeChimneys(original, World.build().chimneys());
            try (var st = original.createStatement()) {
                st.execute("ATTACH DATABASE " + quote(registryPath) + " AS current");
                missing = difference(original, "main", "current");
                extra = difference(original, "current", "main");
            }
        }

        if (missing == 0 && extra == 0) {
            System.out.println("restore check: every chimney of last night's registry can be brought back");
            return true;
        }
        System.out.println("restore check: " + count(missing) + " chimneys of last night's registry are gone for good");
        if (extra > 0) {
            System.out.println("restore check: " + count(extra) + " rows were not in last night's registry");
        }
        return false;
    }

    private static long difference(Connection db, String from, String minus) throws SQLException {
        String columns = "id, address, flue, status, surveyed_in";
        try (var st = db.createStatement();
             var rows = st.executeQuery("SELECT COUNT(*) FROM (SELECT " + columns + " FROM " + from + ".chimney"
                     + " EXCEPT SELECT " + columns + " FROM " + minus + ".chimney)")) {
            rows.next();
            return rows.getLong(1);
        }
    }
}
