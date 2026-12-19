package com.christmastown.registry

import java.nio.file.Files
import java.sql.Connection
import scala.util.Using

import Db.*

object Seed:
  def writeChimneys(db: Connection, chimneys: Seq[ChimneyRow]): Unit =
    db.exec(ChimneySchema)
    db.transaction {
      Using.resource(db.prepareStatement("INSERT INTO chimney (id, address, flue, status, surveyed_in) VALUES (?, ?, ?, ?, ?)")) { insert =>
        for c <- chimneys do
          insert.setLong(1, c.id)
          insert.setString(2, c.address)
          insert.setString(3, c.flue)
          insert.setString(4, c.status)
          insert.setInt(5, c.surveyedIn)
          insert.addBatch()
        insert.executeBatch()
      }
    }

  def seed(): Unit =
    Files.createDirectories(dataDir)
    Files.deleteIfExists(registryFile)
    Files.deleteIfExists(routesFile)

    val world = World.build()

    Using.resource(connect(registryFile))(writeChimneys(_, world.chimneys))

    Using.resource(connect(routesFile)) { routes =>
      routes.exec("CREATE TABLE stop (route TEXT NOT NULL, seq INTEGER NOT NULL, address TEXT NOT NULL, flue TEXT NOT NULL)")
      routes.transaction {
        Using.resource(routes.prepareStatement("INSERT INTO stop (route, seq, address, flue) VALUES (?, ?, ?, ?)")) { insert =>
          for s <- world.stops do
            insert.setString(1, s.route)
            insert.setInt(2, s.seq)
            insert.setString(3, s.address)
            insert.setString(4, s.flue)
            insert.addBatch()
          insert.executeBatch()
        }
      }
    }

    println(s"Registry restored: ${count(world.chimneys.size)} chimneys in $registryFile")
    println(s"Tonight's routes: ${count(world.stops.size)} roof stops in $routesFile")
