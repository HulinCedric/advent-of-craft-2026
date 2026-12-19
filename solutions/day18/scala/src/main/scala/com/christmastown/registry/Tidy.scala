package com.christmastown.registry

import java.nio.file.{Files, Path}
import java.sql.Connection
import java.time.Instant
import java.time.temporal.ChronoUnit
import scala.jdk.CollectionConverters.*
import scala.util.Using

import Db.*

case class Rule(name: String, sql: String)

case class PlannedRule(rule: Rule, ids: List[Long])

object Tidy:
  private val RuleHeader = """^--\s*rule:\s*(.+)$""".r

  def loadRules(file: String): List[Rule] =
    val rules = Files.readAllLines(Path.of(file)).asScala.foldLeft(Vector.empty[Rule]) { (rules, line) =>
      line match
        case RuleHeader(name) => rules :+ Rule(name.trim, "")
        case _ if rules.nonEmpty && !line.trim.startsWith("--") =>
          rules.init :+ rules.last.copy(sql = rules.last.sql + line + "\n")
        case _ => rules
    }
    rules.filter(_.sql.trim.nonEmpty).toList

  // Only live rows can be tidied: rows already marked with deleted_at are skipped.
  def planTidy(db: Connection, rules: List[Rule]): List[PlannedRule] =
    rules.map { rule =>
      val sql = rule.sql.trim.replaceAll(""";\s*$""", "")
      val ids = db.query(
        s"SELECT r.id FROM ($sql) r JOIN chimney c ON c.id = r.id WHERE c.deleted_at IS NULL ORDER BY r.id"
      )(_.getLong(1))
      PlannedRule(rule, ids.distinct)
    }

  def printPlan(db: Connection, plan: List[PlannedRule]): List[Long] =
    db.exec("DROP TABLE IF EXISTS temp.tidy_plan")
    db.exec("CREATE TEMP TABLE tidy_plan (id INTEGER PRIMARY KEY)")
    Using.resource(db.prepareStatement("INSERT OR IGNORE INTO temp.tidy_plan (id) VALUES (?)")) { add =>
      for p <- plan; id <- p.ids do
        add.setLong(1, id)
        add.executeUpdate()
    }

    for PlannedRule(rule, ids) <- plan do
      println(f"  ${rule.name}%-48s ${"-" + count(ids.size)}%9s")
      for id <- ids.take(3) do
        val (address, flue, status) =
          db.query("SELECT address, flue, status FROM chimney WHERE id = ?", id)(rs =>
            (rs.getString(1), rs.getString(2), rs.getString(3))
          ).head
        val left = db.query(
          """SELECT flue FROM chimney WHERE address = ? AND deleted_at IS NULL
               AND id NOT IN (SELECT id FROM temp.tidy_plan) ORDER BY flue""",
          address
        )(_.getString(1))
        val context =
          if left.isEmpty then "nothing left at this address" else s"stays at this address: flue ${left.mkString(", ")}"
        println(s"      #$id  $address  flue $flue  $status   ($context)")

    val total = db.scalar("SELECT COUNT(*) FROM temp.tidy_plan")
    val live = db.scalar("SELECT COUNT(*) FROM chimney WHERE deleted_at IS NULL")
    println(f"  ${"TOTAL"}%-48s ${"-" + count(total)}%9s")
    println(s"  live chimneys: ${count(live)} -> ${count(live - total)}")

    db.query("SELECT id FROM temp.tidy_plan ORDER BY id")(_.getLong(1))

  def applyTidy(db: Connection, ids: List[Long]): String =
    val run = s"tidy-${Instant.now().truncatedTo(ChronoUnit.MILLIS)}"
    db.transaction {
      Using.resource(db.prepareStatement("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL")) { mark =>
        for id <- ids do
          mark.setString(1, run)
          mark.setLong(2, id)
          mark.executeUpdate()
      }
    }
    println(s"tidied ${count(ids.size)} chimneys (run $run)")
    println(s"""undo with: sbt "run undo $run"""")
    run

  def undoTidy(db: Connection, run: Option[String]): Unit =
    run.orElse(db.query("SELECT MAX(deleted_at) FROM chimney")(rs => Option(rs.getString(1))).head) match
      case None => println("Nothing to undo.")
      case Some(target) =>
        val changes = Using.resource(db.prepareStatement("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?")) {
          undo =>
            undo.setString(1, target)
            undo.executeUpdate()
        }
        println(s"undid $target: ${count(changes)} chimneys are back")

  def tidy(db: Connection, rulesFile: String, dryRun: Boolean): Unit =
    val rules = loadRules(rulesFile)
    if rules.isEmpty then
      println(s"No rules in $rulesFile: nothing to tidy.")
    else
      println(s"registry tidy${if dryRun then " --dry-run" else ""}  ($rulesFile)")
      val ids = printPlan(db, planTidy(db, rules))
      if dryRun then println("dry run: nothing was changed")
      else applyTidy(db, ids)
