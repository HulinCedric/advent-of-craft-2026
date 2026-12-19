package com.christmastown.registry;

import java.sql.Connection;
import java.util.List;

/**
 * The Chimney Registry command line.
 * <pre>
 *   java -jar target/chimney-registry.jar seed                                rebuild last night's registry and tonight's routes in data/
 *   java -jar target/chimney-registry.jar tidy [--dry-run] [--rules &lt;file&gt;]   apply the rules of tidy-rules.sql
 *   java -jar target/chimney-registry.jar undo [&lt;run&gt;]                        bring back the rows of one tidy run (default: the latest)
 *   java -jar target/chimney-registry.jar verify [--restore-check]            replay tonight's sleigh routes
 * </pre>
 */
public final class Registry {

    static final String COMMAND = "java -jar target/chimney-registry.jar";

    private Registry() {
    }

    public static void main(String[] args) {
        int exitCode;
        try {
            exitCode = run(List.of(args));
        } catch (Exception e) {
            System.err.println(e.getMessage());
            exitCode = 1;
        }
        System.exit(exitCode);
    }

    private static String option(List<String> args, String name) {
        int i = args.indexOf(name);
        return i >= 0 && i + 1 < args.size() ? args.get(i + 1) : null;
    }

    static int run(List<String> args) throws Exception {
        String command = args.isEmpty() ? "" : args.getFirst();
        List<String> rest = args.isEmpty() ? List.of() : args.subList(1, args.size());
        switch (command) {
            case "seed" -> {
                Seed.seed();
                return 0;
            }
            case "tidy" -> {
                String rules = option(rest, "--rules");
                try (Connection db = Database.openRegistry()) {
                    Tidy.tidy(db, rules != null ? rules : "tidy-rules.sql", rest.contains("--dry-run"));
                }
                return 0;
            }
            case "undo" -> {
                try (Connection db = Database.openRegistry()) {
                    Tidy.undoTidy(db, rest.isEmpty() ? null : rest.getFirst());
                }
                return 0;
            }
            case "verify" -> {
                boolean routesOk;
                try (Connection db = Database.openRegistry()) {
                    routesOk = Verify.replayRoutes(db);
                }
                boolean restorable = !rest.contains("--restore-check") || Verify.restoreCheck(Database.registryFile());
                return routesOk && restorable ? 0 : 1;
            }
            default -> {
                System.out.println(
                        "usage: " + COMMAND + " seed | tidy [--dry-run] [--rules <file>] | undo [<run>] | verify [--restore-check]");
                return command.isEmpty() ? 0 : 1;
            }
        }
    }
}
