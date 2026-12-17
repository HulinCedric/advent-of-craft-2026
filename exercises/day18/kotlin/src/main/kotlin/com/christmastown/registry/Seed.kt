package com.christmastown.registry

import java.nio.file.Files
import java.sql.Connection

fun writeChimneys(db: Connection, chimneys: List<ChimneyRow>) {
    db.exec(CHIMNEY_SCHEMA)
    db.transaction {
        db.prepareStatement(
            "INSERT INTO chimney (id, address, flue, status, surveyed_in) VALUES (?, ?, ?, ?, ?)",
        ).use { insert ->
            for (c in chimneys) {
                insert.setInt(1, c.id)
                insert.setString(2, c.address)
                insert.setString(3, c.flue)
                insert.setString(4, c.status.name)
                insert.setInt(5, c.surveyedIn)
                insert.addBatch()
            }
            insert.executeBatch()
        }
    }
}

fun seed() {
    Files.createDirectories(dataDir())
    Files.deleteIfExists(registryFile())
    Files.deleteIfExists(routesFile())

    val world = buildWorld()

    connect(registryFile()).use { registry -> writeChimneys(registry, world.chimneys) }

    connect(routesFile()).use { routes ->
        routes.exec("CREATE TABLE stop (route TEXT NOT NULL, seq INTEGER NOT NULL, address TEXT NOT NULL, flue TEXT NOT NULL)")
        routes.transaction {
            routes.prepareStatement("INSERT INTO stop (route, seq, address, flue) VALUES (?, ?, ?, ?)").use { insert ->
                for (s in world.stops) {
                    insert.setString(1, s.route)
                    insert.setInt(2, s.seq)
                    insert.setString(3, s.address)
                    insert.setString(4, s.flue)
                    insert.addBatch()
                }
                insert.executeBatch()
            }
        }
    }

    println("Registry restored: ${count(world.chimneys.size)} chimneys in ${registryFile()}")
    println("Tonight's routes: ${count(world.stops.size)} roof stops in ${routesFile()}")
}
