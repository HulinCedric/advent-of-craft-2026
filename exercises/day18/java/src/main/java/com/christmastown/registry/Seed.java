package com.christmastown.registry;

import static com.christmastown.registry.Database.count;

import com.christmastown.registry.World.Chimney;
import com.christmastown.registry.World.RoofStop;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

final class Seed {

    private Seed() {
    }

    static void writeChimneys(Connection db, List<Chimney> chimneys) throws SQLException {
        try (var schema = db.createStatement()) {
            schema.executeUpdate(Database.CHIMNEY_SCHEMA);
        }
        try (var insert = db.prepareStatement(
                "INSERT INTO chimney (id, address, flue, status, surveyed_in) VALUES (?, ?, ?, ?, ?)")) {
            db.setAutoCommit(false);
            for (Chimney c : chimneys) {
                insert.setInt(1, c.id());
                insert.setString(2, c.address());
                insert.setString(3, c.flue());
                insert.setString(4, c.status().name());
                insert.setInt(5, c.surveyedIn());
                insert.addBatch();
            }
            insert.executeBatch();
            db.commit();
        } finally {
            db.setAutoCommit(true);
        }
    }

    private static void writeStops(Connection db, List<RoofStop> stops) throws SQLException {
        try (var schema = db.createStatement()) {
            schema.executeUpdate(
                    "CREATE TABLE stop (route TEXT NOT NULL, seq INTEGER NOT NULL, address TEXT NOT NULL, flue TEXT NOT NULL)");
        }
        try (var insert = db.prepareStatement("INSERT INTO stop (route, seq, address, flue) VALUES (?, ?, ?, ?)")) {
            db.setAutoCommit(false);
            for (RoofStop s : stops) {
                insert.setString(1, s.route());
                insert.setInt(2, s.seq());
                insert.setString(3, s.address());
                insert.setString(4, s.flue());
                insert.addBatch();
            }
            insert.executeBatch();
            db.commit();
        } finally {
            db.setAutoCommit(true);
        }
    }

    static void seed() throws IOException, SQLException {
        Files.createDirectories(Database.dataDir());
        Files.deleteIfExists(Database.registryFile());
        Files.deleteIfExists(Database.routesFile());

        World world = World.build();

        try (Connection registry = Database.open(Database.registryFile())) {
            writeChimneys(registry, world.chimneys());
        }
        try (Connection routes = Database.open(Database.routesFile())) {
            writeStops(routes, world.stops());
        }

        System.out.println("Registry restored: " + count(world.chimneys().size()) + " chimneys in " + Database.registryFile());
        System.out.println("Tonight's routes: " + count(world.stops().size()) + " roof stops in " + Database.routesFile());
    }
}
