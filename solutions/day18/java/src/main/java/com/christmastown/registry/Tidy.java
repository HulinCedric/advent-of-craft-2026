package com.christmastown.registry;

import static com.christmastown.registry.Database.count;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Tidy {

    record Rule(String name, String sql) {
    }

    record PlannedRule(Rule rule, List<Integer> ids) {
    }

    private static final Pattern RULE_HEADER = Pattern.compile("^--\\s*rule:\\s*(.+)$");

    private Tidy() {
    }

    static List<Rule> loadRules(String file) throws IOException {
        var rules = new ArrayList<Rule>();
        String name = null;
        var sql = new StringBuilder();
        for (String line : Files.readString(Path.of(file)).lines().toList()) {
            Matcher header = RULE_HEADER.matcher(line);
            if (header.matches()) {
                addRule(rules, name, sql);
                name = header.group(1).trim();
                sql = new StringBuilder();
            } else if (name != null && !line.trim().startsWith("--")) {
                sql.append(line).append('\n');
            }
        }
        addRule(rules, name, sql);
        return rules;
    }

    private static void addRule(List<Rule> rules, String name, StringBuilder sql) {
        if (name != null && !sql.toString().isBlank()) {
            rules.add(new Rule(name, sql.toString()));
        }
    }

    // Only live rows can be tidied: rows already marked with deleted_at are skipped.
    static List<PlannedRule> planTidy(Connection db, List<Rule> rules) throws SQLException {
        var plan = new ArrayList<PlannedRule>();
        for (Rule rule : rules) {
            String sql = rule.sql().trim().replaceAll(";\\s*$", "");
            var ids = new LinkedHashSet<Integer>();
            try (var select = db.prepareStatement(
                    "SELECT r.id AS id FROM (" + sql + ") r JOIN chimney c ON c.id = r.id"
                            + " WHERE c.deleted_at IS NULL ORDER BY r.id");
                 var rows = select.executeQuery()) {
                while (rows.next()) {
                    ids.add(rows.getInt("id"));
                }
            }
            plan.add(new PlannedRule(rule, List.copyOf(ids)));
        }
        return plan;
    }

    static List<Integer> printPlan(Connection db, List<PlannedRule> plan) throws SQLException {
        try (var st = db.createStatement()) {
            st.executeUpdate("DROP TABLE IF EXISTS temp.tidy_plan");
            st.executeUpdate("CREATE TEMP TABLE tidy_plan (id INTEGER PRIMARY KEY)");
        }
        try (var add = db.prepareStatement("INSERT OR IGNORE INTO temp.tidy_plan (id) VALUES (?)")) {
            for (PlannedRule p : plan) {
                for (int id : p.ids()) {
                    add.setInt(1, id);
                    add.executeUpdate();
                }
            }
        }

        try (var sample = db.prepareStatement("SELECT id, address, flue, status FROM chimney WHERE id = ?");
             var stays = db.prepareStatement("""
                     SELECT flue FROM chimney WHERE address = ? AND deleted_at IS NULL
                        AND id NOT IN (SELECT id FROM temp.tidy_plan) ORDER BY flue""")) {
            for (PlannedRule p : plan) {
                System.out.printf("  %-48s %9s%n", p.rule().name(), "-" + count(p.ids().size()));
                for (int id : p.ids().subList(0, Math.min(3, p.ids().size()))) {
                    printSample(sample, stays, id);
                }
            }
        }

        long total = scalar(db, "SELECT COUNT(*) FROM temp.tidy_plan");
        long live = scalar(db, "SELECT COUNT(*) FROM chimney WHERE deleted_at IS NULL");
        System.out.printf("  %-48s %9s%n", "TOTAL", "-" + count(total));
        System.out.println("  live chimneys: " + count(live) + " -> " + count(live - total));

        var ids = new ArrayList<Integer>();
        try (var st = db.createStatement(); var rows = st.executeQuery("SELECT id FROM temp.tidy_plan ORDER BY id")) {
            while (rows.next()) {
                ids.add(rows.getInt(1));
            }
        }
        return ids;
    }

    private static void printSample(PreparedStatement sample, PreparedStatement stays, int id) throws SQLException {
        sample.setInt(1, id);
        try (var row = sample.executeQuery()) {
            row.next();
            String address = row.getString("address");
            var left = new ArrayList<String>();
            stays.setString(1, address);
            try (var flues = stays.executeQuery()) {
                while (flues.next()) {
                    left.add(flues.getString(1));
                }
            }
            String context = left.isEmpty()
                    ? "nothing left at this address"
                    : "stays at this address: flue " + String.join(", ", left);
            System.out.printf("      #%d  %s  flue %s  %s   (%s)%n",
                    row.getInt("id"), address, row.getString("flue"), row.getString("status"), context);
        }
    }

    private static long scalar(Connection db, String sql) throws SQLException {
        try (var st = db.createStatement(); var rows = st.executeQuery(sql)) {
            rows.next();
            return rows.getLong(1);
        }
    }

    private static final DateTimeFormatter RUN_ID =
            DateTimeFormatter.ofPattern("'tidy-'yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    static String applyTidy(Connection db, List<Integer> ids) throws SQLException {
        String run = RUN_ID.format(Instant.now());
        try (var mark = db.prepareStatement("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL")) {
            db.setAutoCommit(false);
            for (int id : ids) {
                mark.setString(1, run);
                mark.setInt(2, id);
                mark.executeUpdate();
            }
            db.commit();
        } finally {
            db.setAutoCommit(true);
        }
        System.out.println("tidied " + count(ids.size()) + " chimneys (run " + run + ")");
        System.out.println("undo with: " + Registry.COMMAND + " undo " + run);
        return run;
    }

    static void undoTidy(Connection db, String run) throws SQLException {
        String target = run;
        if (target == null) {
            try (var st = db.createStatement(); var rows = st.executeQuery("SELECT MAX(deleted_at) FROM chimney")) {
                rows.next();
                target = rows.getString(1);
            }
        }
        if (target == null) {
            System.out.println("Nothing to undo.");
            return;
        }
        try (var restore = db.prepareStatement("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?")) {
            restore.setString(1, target);
            int back = restore.executeUpdate();
            System.out.println("undid " + target + ": " + count(back) + " chimneys are back");
        }
    }

    static void tidy(Connection db, String rulesFile, boolean dryRun) throws IOException, SQLException {
        List<Rule> rules = loadRules(rulesFile);
        if (rules.isEmpty()) {
            System.out.println("No rules in " + rulesFile + ": nothing to tidy.");
            return;
        }
        System.out.println("registry tidy" + (dryRun ? " --dry-run" : "") + "  (" + rulesFile + ")");
        List<Integer> ids = printPlan(db, planTidy(db, rules));
        if (dryRun) {
            System.out.println("dry run: nothing was changed");
            return;
        }
        applyTidy(db, ids);
    }
}
