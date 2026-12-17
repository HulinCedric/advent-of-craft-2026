package com.christmastown.registry

import java.nio.file.Path
import java.sql.{Connection, DriverManager}
import scala.util.Using

import Db.*

object Verify:
  // The sleigh lands on every roof of its route and checks each flue it sees against the registry.
  // A BRICKED flue is skipped. A flue the registry does not know is tried, and Santa gets stuck in it.
  def replayRoutes(db: Connection): Boolean =
    db.exec(s"ATTACH DATABASE ${quote(routesFile)} AS routes")
    try
      val known = "(SELECT address, flue FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)"
      val results = db.query(
        s"""SELECT s.route, COUNT(*), SUM(k.address IS NULL)
              FROM routes.stop s LEFT JOIN $known k ON k.address = s.address AND k.flue = s.flue
             GROUP BY s.route ORDER BY s.route"""
      )(rs => (rs.getString(1), rs.getLong(2), rs.getLong(3)))
      val examples = db.query(
        s"""SELECT s.address, s.flue
              FROM routes.stop s LEFT JOIN $known k ON k.address = s.address AND k.flue = s.flue
             WHERE k.address IS NULL ORDER BY s.route, s.seq LIMIT 5"""
      )(rs => (rs.getString(1), rs.getString(2)))

      val total = results.map(_._2).sum
      println(s"Replaying tonight's routes (${results.size} routes, ${count(total)} roof stops)")
      for (route, stops, stuck) <- results do
        val verdict = if stuck == 0 then "OK" else s"STUCK in ${count(stuck)} chimneys"
        println(f"  route $route%-10s ${count(stops)}%8s stops   $verdict")
      for (address, flue) <- examples do
        println(s"  stuck: $address: flue $flue is on the roof, not in the registry")

      val duplicates = db.scalar(
        """SELECT COALESCE(SUM(n - 1), 0) FROM
             (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue HAVING COUNT(*) > 1)"""
      )
      println(s"duplicates left (same address + same flue): ${count(duplicates)}")

      results.forall(_._3 == 0)
    finally db.exec("DETACH DATABASE routes")

  // Last night's registry is rebuilt in memory and compared with this one, ignoring deleted_at.
  def restoreCheck(registryPath: Path): Boolean =
    Using.resource(DriverManager.getConnection("jdbc:sqlite::memory:")) { original =>
      Seed.writeChimneys(original, World.build().chimneys)
      original.exec(s"ATTACH DATABASE ${quote(registryPath)} AS current")
      val columns = "id, address, flue, status, surveyed_in"
      def difference(from: String, minus: String): Long =
        original.scalar(
          s"SELECT COUNT(*) FROM (SELECT $columns FROM $from.chimney EXCEPT SELECT $columns FROM $minus.chimney)"
        )
      val missing = difference("main", "current")
      val extra = difference("current", "main")

      if missing == 0 && extra == 0 then
        println("restore check: every chimney of last night's registry can be brought back")
        true
      else
        println(s"restore check: ${count(missing)} chimneys of last night's registry are gone for good")
        if extra > 0 then println(s"restore check: ${count(extra)} rows were not in last night's registry")
        false
    }
