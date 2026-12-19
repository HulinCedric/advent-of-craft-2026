package com.christmastown.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import com.christmastown.registry.World.Chimney;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Alberon's judge. It rebuilds last night's registry in a temporary folder, runs your tidy on it
 * (the {@code tidy} command with your tidy-rules.sql, in its own JVM), then checks the result with its own queries.
 */
@DisplayName("the tidied registry")
class JudgeTest {

    @TempDir
    static Path data;

    private static Connection registry;

    private record Row(int id, String address, String flue, String status, int surveyedIn) {
    }

    private static void run(String... args) throws Exception {
        var command = new ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "--enable-native-access=ALL-UNNAMED",
                "-cp", System.getProperty("java.class.path"),
                Registry.class.getName()));
        command.addAll(List.of(args));
        var process = new ProcessBuilder(command)
                .directory(Path.of("").toAbsolutePath().toFile())
                .redirectErrorStream(true);
        process.environment().put("REGISTRY_DATA", data.toString());
        Process running = process.start();
        String output = new String(running.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (!running.waitFor(120, TimeUnit.SECONDS) || running.exitValue() != 0) {
            fail("'" + String.join(" ", args) + "' failed:\n" + output);
        }
    }

    private static long scalar(String sql) throws SQLException {
        try (var st = registry.createStatement(); var rows = st.executeQuery(sql)) {
            rows.next();
            return rows.getLong(1);
        }
    }

    @BeforeAll
    static void tidyAFreshRegistry() throws Exception {
        run("seed");
        run("tidy");
        registry = DriverManager.getConnection("jdbc:sqlite:" + data.resolve("registry.db"));
        try (var st = registry.createStatement()) {
            st.execute("ATTACH DATABASE '" + data.resolve("routes.db").toString().replace("'", "''") + "' AS routes");
        }
    }

    @AfterAll
    static void close() throws SQLException {
        if (registry != null) {
            registry.close();
        }
    }

    @Test
    @DisplayName("tonight's sleigh routes: no flue on a roof is missing from the registry")
    void tonights_sleigh_routes() throws SQLException {
        long stuck = scalar("""
                SELECT COUNT(*) FROM routes.stop s
                  LEFT JOIN (SELECT DISTINCT address, flue FROM chimney WHERE deleted_at IS NULL) c
                    ON c.address = s.address AND c.flue = s.flue
                 WHERE c.address IS NULL""");
        assertEquals(0, stuck, "roof stops where Santa would get stuck");
    }

    @Test
    @DisplayName("the real duplicates are gone (same address and same flue)")
    void the_real_duplicates_are_gone() throws SQLException {
        long duplicates = scalar("""
                SELECT COALESCE(SUM(n - 1), 0) FROM
                  (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)""");
        assertEquals(0, duplicates, "duplicate rows still live");
    }

    @Test
    @DisplayName("every chimney of last night's registry can still be brought back")
    void every_chimney_can_still_be_brought_back() throws SQLException {
        Map<Integer, Row> now = new HashMap<>();
        try (var st = registry.createStatement();
             var rows = st.executeQuery("SELECT id, address, flue, status, surveyed_in FROM chimney")) {
            while (rows.next()) {
                now.put(rows.getInt("id"), new Row(rows.getInt("id"), rows.getString("address"),
                        rows.getString("flue"), rows.getString("status"), rows.getInt("surveyed_in")));
            }
        }
        List<Chimney> original = World.build().chimneys();
        long goneForGood = original.stream()
                .filter(c -> !new Row(c.id(), c.address(), c.flue(), c.status().name(), c.surveyedIn()).equals(now.get(c.id())))
                .count();
        assertEquals(0, goneForGood, "chimneys of last night's registry that are gone for good");
        assertEquals(original.size(), now.size(), "rows in the registry");
    }
}
