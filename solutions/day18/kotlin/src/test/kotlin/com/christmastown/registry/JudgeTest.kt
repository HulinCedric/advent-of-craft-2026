// Alberon's judge. It rebuilds last night's registry in a temporary folder, runs your tidy on it
// (the `tidy` command, with your tidy-rules.sql), then checks the result with its own queries.
package com.christmastown.registry

import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import kotlin.io.path.deleteRecursively
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class JudgeTest {
    private val project = Path.of("").toAbsolutePath()
    private lateinit var data: Path
    private lateinit var registry: Connection

    private fun run(vararg args: String) {
        val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val process = ProcessBuilder(
            java, "--enable-native-access=ALL-UNNAMED", "-cp", System.getProperty("java.class.path"),
            "com.christmastown.registry.RegistryKt", *args,
        ).directory(project.toFile()).redirectErrorStream(true)
            .apply { environment()["REGISTRY_DATA"] = data.toString() }
            .start()
        val output = process.inputStream.bufferedReader().readText()
        check(process.waitFor() == 0) { "registry ${args.joinToString(" ")} failed:\n$output" }
    }

    private fun scalar(sql: String): Int =
        registry.createStatement().use { it.executeQuery(sql).use { rs -> rs.next(); rs.getInt(1) } }

    @BeforeAll
    fun tidyAFreshRegistry() {
        data = Files.createTempDirectory("chimney-registry-")
        run("seed")
        run("tidy")
        registry = DriverManager.getConnection("jdbc:sqlite:${data.resolve("registry.db")}")
        val routes = data.resolve("routes.db").toString().replace("'", "''")
        registry.createStatement().use { it.execute("ATTACH DATABASE '$routes' AS routes") }
    }

    @AfterAll
    @OptIn(kotlin.io.path.ExperimentalPathApi::class)
    fun cleanUp() {
        if (::registry.isInitialized) registry.close()
        data.deleteRecursively()
    }

    @Test
    fun `tonight's sleigh routes - no flue on a roof is missing from the registry`() {
        val stuck = scalar(
            """SELECT COUNT(*) FROM routes.stop s
                 LEFT JOIN (SELECT DISTINCT address, flue FROM chimney WHERE deleted_at IS NULL) c
                   ON c.address = s.address AND c.flue = s.flue
                WHERE c.address IS NULL""",
        )
        assertEquals(0, stuck, "roof stops where Santa would get stuck")
    }

    @Test
    fun `the real duplicates are gone (same address and same flue)`() {
        val duplicates = scalar(
            """SELECT COALESCE(SUM(n - 1), 0) FROM
                 (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)""",
        )
        assertEquals(0, duplicates, "duplicate rows still live")
    }

    @Test
    fun `every chimney of last night's registry can still be brought back`() {
        val now = mutableMapOf<Int, ChimneyRow>()
        registry.createStatement().use { statement ->
            statement.executeQuery("SELECT id, address, flue, status, surveyed_in FROM chimney ORDER BY id").use { rs ->
                while (rs.next()) {
                    val row = ChimneyRow(
                        rs.getInt("id"), rs.getString("address"), rs.getString("flue"),
                        Status.valueOf(rs.getString("status")), rs.getInt("surveyed_in"),
                    )
                    now[row.id] = row
                }
            }
        }
        val original = buildWorld().chimneys
        val goneForGood = original.count { now[it.id] != it }
        assertEquals(0, goneForGood, "chimneys of last night's registry that are gone for good")
        assertEquals(original.size, now.size, "rows in the registry")
    }
}
