package com.christmastown.registry

import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class Rule(val name: String, val sql: String)

data class PlannedRule(val rule: Rule, val ids: List<Int>)

private val RULE_HEADER = Regex("""^--\s*rule:\s*(.+)$""")

fun loadRules(file: String): List<Rule> {
    val rules = mutableListOf<Pair<String, StringBuilder>>()
    for (line in Files.readString(Path.of(file)).lines()) {
        val header = RULE_HEADER.find(line)
        if (header != null) {
            rules += header.groupValues[1].trim() to StringBuilder()
        } else if (rules.isNotEmpty() && !line.trim().startsWith("--")) {
            rules.last().second.append(line).append('\n')
        }
    }
    return rules.map { (name, sql) -> Rule(name, sql.toString()) }.filter { it.sql.isNotBlank() }
}

// Only live rows can be tidied: rows already marked with deleted_at are skipped.
fun planTidy(db: Connection, rules: List<Rule>): List<PlannedRule> = rules.map { rule ->
    val sql = rule.sql.trim().replace(Regex(""";\s*$"""), "")
    val ids = db.query(
        "SELECT r.id AS id FROM ($sql) r JOIN chimney c ON c.id = r.id WHERE c.deleted_at IS NULL ORDER BY r.id",
    ) { it.getInt("id") }
    PlannedRule(rule, ids.distinct())
}

fun printPlan(db: Connection, plan: List<PlannedRule>): List<Int> {
    db.exec("DROP TABLE IF EXISTS temp.tidy_plan")
    db.exec("CREATE TEMP TABLE tidy_plan (id INTEGER PRIMARY KEY)")
    db.prepareStatement("INSERT OR IGNORE INTO temp.tidy_plan (id) VALUES (?)").use { add ->
        for (p in plan) for (id in p.ids) {
            add.setInt(1, id)
            add.executeUpdate()
        }
    }

    for ((rule, ids) in plan) {
        println("  ${rule.name.padEnd(48)} ${("-" + count(ids.size)).padStart(9)}")
        for (id in ids.take(3)) {
            val (address, flue, status) = db.query("SELECT address, flue, status FROM chimney WHERE id = ?", id) {
                Triple(it.getString("address"), it.getString("flue"), it.getString("status"))
            }.single()
            val left = db.query(
                """SELECT flue FROM chimney WHERE address = ? AND deleted_at IS NULL
                     AND id NOT IN (SELECT id FROM temp.tidy_plan) ORDER BY flue""",
                address,
            ) { it.getString("flue") }
            val context =
                if (left.isEmpty()) "nothing left at this address" else "stays at this address: flue ${left.joinToString(", ")}"
            println("      #$id  $address  flue $flue  $status   ($context)")
        }
    }

    val total = db.scalar("SELECT COUNT(*) FROM temp.tidy_plan")
    val live = db.scalar("SELECT COUNT(*) FROM chimney WHERE deleted_at IS NULL")
    println("  ${"TOTAL".padEnd(48)} ${("-" + count(total)).padStart(9)}")
    println("  live chimneys: ${count(live)} -> ${count(live - total)}")

    return db.query("SELECT id FROM temp.tidy_plan ORDER BY id") { it.getInt("id") }
}

private val RUN_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)

fun applyTidy(db: Connection, ids: List<Int>): String {
    val run = "tidy-${RUN_STAMP.format(Instant.now())}"
    db.transaction {
        db.prepareStatement("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL").use { mark ->
            for (id in ids) {
                mark.setString(1, run)
                mark.setInt(2, id)
                mark.executeUpdate()
            }
        }
    }
    println("tidied ${count(ids.size)} chimneys (run $run)")
    println("undo with: ./gradlew -q run --args=\"undo $run\"")
    return run
}

fun undoTidy(db: Connection, run: String? = null) {
    val target = run ?: db.query("SELECT MAX(deleted_at) FROM chimney") { it.getString(1) }.single()
    if (target == null) {
        println("Nothing to undo.")
        return
    }
    val back = db.prepareStatement("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?").use {
        it.setString(1, target)
        it.executeUpdate()
    }
    println("undid $target: ${count(back)} chimneys are back")
}

fun tidy(db: Connection, rulesFile: String, dryRun: Boolean) {
    val rules = loadRules(rulesFile)
    if (rules.isEmpty()) {
        println("No rules in $rulesFile: nothing to tidy.")
        return
    }
    println("registry tidy${if (dryRun) " --dry-run" else ""}  ($rulesFile)")
    val ids = printPlan(db, planTidy(db, rules))
    if (dryRun) {
        println("dry run: nothing was changed")
        return
    }
    applyTidy(db, ids)
}
