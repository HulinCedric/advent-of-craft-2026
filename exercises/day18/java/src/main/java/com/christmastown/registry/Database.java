package com.christmastown.registry;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;

final class Database {

    static final String CHIMNEY_SCHEMA = """
            CREATE TABLE chimney (
              id          INTEGER PRIMARY KEY,
              address     TEXT    NOT NULL,
              flue        TEXT    NOT NULL,
              status      TEXT    NOT NULL,
              surveyed_in INTEGER NOT NULL,
              deleted_at  TEXT
            )""";

    private Database() {
    }

    static Path dataDir() {
        String dir = System.getenv("REGISTRY_DATA");
        return (dir != null ? Path.of(dir) : Path.of("data")).toAbsolutePath();
    }

    static Path registryFile() {
        return dataDir().resolve("registry.db");
    }

    static Path routesFile() {
        return dataDir().resolve("routes.db");
    }

    static Connection open(Path file) throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + file);
    }

    static Connection inMemory() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite::memory:");
    }

    static Connection openRegistry() throws SQLException {
        if (!Files.exists(registryFile())) {
            throw new IllegalStateException(
                    "No registry in " + dataDir() + ". Run \"" + Registry.COMMAND + " seed\" first.");
        }
        return open(registryFile());
    }

    static String quote(Path path) {
        return "'" + path.toString().replace("'", "''") + "'";
    }

    static String count(long n) {
        return String.format(Locale.US, "%,d", n);
    }
}
