package com.christmastown.registry

import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.util.Locale

fun dataDir(): Path = Path.of(System.getenv("REGISTRY_DATA") ?: "data").toAbsolutePath()

fun registryFile(): Path = dataDir().resolve("registry.db")
fun routesFile(): Path = dataDir().resolve("routes.db")

const val CHIMNEY_SCHEMA = """
  CREATE TABLE chimney (
    id          INTEGER PRIMARY KEY,
    address     TEXT    NOT NULL,
    flue        TEXT    NOT NULL,
    status      TEXT    NOT NULL,
    surveyed_in INTEGER NOT NULL,
    deleted_at  TEXT
  )
"""

fun connect(file: Path): Connection = DriverManager.getConnection("jdbc:sqlite:$file")

fun openRegistry(): Connection {
    if (!Files.exists(registryFile())) {
        throw IllegalStateException("No registry in ${dataDir()}. Run \"./gradlew -q run --args=seed\" first.")
    }
    return connect(registryFile())
}

fun count(n: Int): String = String.format(Locale.US, "%,d", n)

fun quote(path: Path): String = "'" + path.toString().replace("'", "''") + "'"

fun Connection.exec(sql: String) {
    createStatement().use { it.execute(sql) }
}

fun <T> Connection.query(sql: String, vararg params: Any?, row: (ResultSet) -> T): List<T> =
    prepareStatement(sql).use { statement ->
        params.forEachIndexed { i, p -> statement.setObject(i + 1, p) }
        statement.executeQuery().use { rs ->
            buildList { while (rs.next()) add(row(rs)) }
        }
    }

fun Connection.scalar(sql: String, vararg params: Any?): Int = query(sql, *params) { it.getInt(1) }.single()

fun Connection.transaction(block: () -> Unit) {
    autoCommit = false
    try {
        block()
        commit()
    } catch (e: Exception) {
        rollback()
        throw e
    } finally {
        autoCommit = true
    }
}
