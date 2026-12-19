// The Chimney Registry command line.
//   sbt "run seed"                                rebuild last night's registry and tonight's routes in data/
//   sbt "run tidy [--dry-run] [--rules <file>]"   apply the rules of tidy-rules.sql
//   sbt "run undo [<run>]"                        bring back the rows of one tidy run (default: the latest)
//   sbt "run verify [--restore-check]"            replay tonight's sleigh routes
package com.christmastown.registry

import scala.util.Using

import Db.*

object Registry:
  private def option(args: List[String], name: String): Option[String] =
    args.dropWhile(_ != name).drop(1).headOption

  def run(args: List[String]): Int = args match
    case "seed" :: _ =>
      Seed.seed()
      0
    case "tidy" :: rest =>
      Using.resource(openRegistry())(Tidy.tidy(_, option(rest, "--rules").getOrElse("tidy-rules.sql"), rest.contains("--dry-run")))
      0
    case "undo" :: rest =>
      Using.resource(openRegistry())(Tidy.undoTidy(_, rest.headOption))
      0
    case "verify" :: rest =>
      val routesOk = Using.resource(openRegistry())(Verify.replayRoutes)
      val restorable = if rest.contains("--restore-check") then Verify.restoreCheck(registryFile) else true
      if routesOk && restorable then 0 else 1
    case command =>
      println("""usage: sbt "run seed | tidy [--dry-run] [--rules <file>] | undo [<run>] | verify [--restore-check]"""")
      if command.isEmpty then 0 else 1

  def main(args: Array[String]): Unit =
    val code =
      try run(args.toList)
      catch
        case e: IllegalStateException =>
          System.err.println(e.getMessage)
          1
    sys.exit(code)
