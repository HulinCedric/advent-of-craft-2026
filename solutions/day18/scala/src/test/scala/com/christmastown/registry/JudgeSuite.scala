// Alberon's judge. It rebuilds last night's registry in a temporary folder, runs your tidy on it
// (the `tidy` command, with your tidy-rules.sql), then checks the result with its own queries.
package com.christmastown.registry

import java.nio.file.{Files, Path}
import java.sql.{Connection, DriverManager}
import scala.util.Using

class JudgeSuite extends munit.FunSuite:
  private var data: Path = scala.compiletime.uninitialized
  private var registry: Connection = scala.compiletime.uninitialized

  private def run(args: String*): Unit =
    val java = Path.of(System.getProperty("java.home"), "bin", "java").toString
    val command = Seq(
      java, "--enable-native-access=ALL-UNNAMED", "-cp", System.getProperty("registry.classpath"),
      "com.christmastown.registry.Registry"
    ) ++ args
    val builder = ProcessBuilder(command*).directory(Path.of("").toAbsolutePath.toFile).redirectErrorStream(true)
    builder.environment().put("REGISTRY_DATA", data.toString)
    val process = builder.start()
    val output = String(process.getInputStream.readAllBytes())
    assert(process.waitFor() == 0, s"registry ${args.mkString(" ")} failed:\n$output")

  private def scalar(sql: String): Long =
    Using.resource(registry.createStatement())(s => Using.resource(s.executeQuery(sql)) { rs => rs.next(); rs.getLong(1) })

  override def beforeAll(): Unit =
    data = Files.createTempDirectory("chimney-registry-")
    run("seed")
    run("tidy")
    registry = DriverManager.getConnection(s"jdbc:sqlite:${data.resolve("registry.db")}")
    val routes = data.resolve("routes.db").toString.replace("'", "''")
    Using.resource(registry.createStatement())(_.execute(s"ATTACH DATABASE '$routes' AS routes"))

  override def afterAll(): Unit =
    if registry != null then registry.close()
    Files.walk(data).sorted(java.util.Comparator.reverseOrder()).forEach(Files.delete)

  test("tonight's sleigh routes: no flue on a roof is missing from the registry") {
    val stuck = scalar(
      """SELECT COUNT(*) FROM routes.stop s
           LEFT JOIN (SELECT DISTINCT address, flue FROM chimney WHERE deleted_at IS NULL) c
             ON c.address = s.address AND c.flue = s.flue
          WHERE c.address IS NULL"""
    )
    assertEquals(stuck, 0L, "roof stops where Santa would get stuck")
  }

  test("the real duplicates are gone (same address and same flue)") {
    val duplicates = scalar(
      """SELECT COALESCE(SUM(n - 1), 0) FROM
           (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)"""
    )
    assertEquals(duplicates, 0L, "duplicate rows still live")
  }

  test("every chimney of last night's registry can still be brought back") {
    val rows = Using.resource(registry.createStatement()) { s =>
      Using.resource(s.executeQuery("SELECT id, address, flue, status, surveyed_in FROM chimney ORDER BY id")) { rs =>
        Iterator.continually(rs).takeWhile(_.next())
          .map(r => ChimneyRow(r.getLong(1), r.getString(2), r.getString(3), r.getString(4), r.getInt(5)))
          .toVector
      }
    }
    val now = rows.map(r => r.id -> r).toMap
    val original = World.build().chimneys
    val goneForGood = original.count(c => !now.get(c.id).contains(c))
    assertEquals(goneForGood, 0, "chimneys of last night's registry that are gone for good")
    assertEquals(rows.size, original.size, "rows in the registry")
  }
