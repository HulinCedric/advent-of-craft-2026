package com.christmastown.registry

import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager

private data class RouteResult(val route: String, val stops: Int, val stuck: Int)

// The sleigh lands on every roof of its route and checks each flue it sees against the registry.
// A BRICKED flue is skipped. A flue the registry does not know is tried, and Santa gets stuck in it.
fun replayRoutes(db: Connection): Boolean {
    db.exec("ATTACH DATABASE ${quote(routesFile())} AS routes")
    try {
        val known = "(SELECT address, flue FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)"
        val results = db.query(
            """SELECT s.route AS route, COUNT(*) AS stops, SUM(k.address IS NULL) AS stuck
                 FROM routes.stop s LEFT JOIN $known k ON k.address = s.address AND k.flue = s.flue
                GROUP BY s.route ORDER BY s.route""",
        ) { RouteResult(it.getString("route"), it.getInt("stops"), it.getInt("stuck")) }
        val examples = db.query(
            """SELECT s.address AS address, s.flue AS flue
                 FROM routes.stop s LEFT JOIN $known k ON k.address = s.address AND k.flue = s.flue
                WHERE k.address IS NULL ORDER BY s.route, s.seq LIMIT 5""",
        ) { it.getString("address") to it.getString("flue") }

        val total = results.sumOf { it.stops }
        println("Replaying tonight's routes (${results.size} routes, ${count(total)} roof stops)")
        for (r in results) {
            val verdict = if (r.stuck == 0) "OK" else "STUCK in ${count(r.stuck)} chimneys"
            println("  route ${r.route.padEnd(10)} ${count(r.stops).padStart(8)} stops   $verdict")
        }
        for ((address, flue) in examples) {
            println("  stuck: $address: flue $flue is on the roof, not in the registry")
        }

        val duplicates = db.scalar(
            """SELECT COALESCE(SUM(n - 1), 0) FROM
                 (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue HAVING COUNT(*) > 1)""",
        )
        println("duplicates left (same address + same flue): ${count(duplicates)}")

        return results.all { it.stuck == 0 }
    } finally {
        db.exec("DETACH DATABASE routes")
    }
}

// Last night's registry is rebuilt in memory and compared with this one, ignoring deleted_at.
fun restoreCheck(registryPath: Path): Boolean {
    val (missing, extra) = DriverManager.getConnection("jdbc:sqlite::memory:").use { original ->
        writeChimneys(original, buildWorld().chimneys)
        original.exec("ATTACH DATABASE ${quote(registryPath)} AS current")
        val columns = "id, address, flue, status, surveyed_in"
        fun difference(from: String, minus: String) = original.scalar(
            "SELECT COUNT(*) FROM (SELECT $columns FROM $from.chimney EXCEPT SELECT $columns FROM $minus.chimney)",
        )
        difference("main", "current") to difference("current", "main")
    }

    if (missing == 0 && extra == 0) {
        println("restore check: every chimney of last night's registry can be brought back")
        return true
    }
    println("restore check: ${count(missing)} chimneys of last night's registry are gone for good")
    if (extra > 0) println("restore check: ${count(extra)} rows were not in last night's registry")
    return false
}
