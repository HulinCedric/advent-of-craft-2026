package com.christmastown.registry

import java.nio.file.{Files, Path}
import java.sql.{Connection, DriverManager, ResultSet}
import java.util.Locale
import scala.util.Using

object Db:
  def dataDir: Path = Path.of(sys.env.getOrElse("REGISTRY_DATA", "data")).toAbsolutePath

  def registryFile: Path = dataDir.resolve("registry.db")
  def routesFile: Path = dataDir.resolve("routes.db")

  val ChimneySchema: String = """
    CREATE TABLE chimney (
      id          INTEGER PRIMARY KEY,
      address     TEXT    NOT NULL,
      flue        TEXT    NOT NULL,
      status      TEXT    NOT NULL,
      surveyed_in INTEGER NOT NULL,
      deleted_at  TEXT
    )
  """

  def connect(file: Path): Connection = DriverManager.getConnection(s"jdbc:sqlite:$file")

  def openRegistry(): Connection =
    if !Files.exists(registryFile) then
      throw IllegalStateException(s"""No registry in $dataDir. Run "sbt \"run seed\"" first.""")
    connect(registryFile)

  def count(n: Long): String = String.format(Locale.US, "%,d", n)

  def quote(path: Path): String = "'" + path.toString.replace("'", "''") + "'"

  extension (db: Connection)
    def exec(sql: String): Unit = Using.resource(db.createStatement())(_.execute(sql))

    def query[T](sql: String, params: Any*)(row: ResultSet => T): List[T] =
      Using.resource(db.prepareStatement(sql)) { statement =>
        params.zipWithIndex.foreach((p, i) => statement.setObject(i + 1, p))
        Using.resource(statement.executeQuery()) { rs =>
          Iterator.continually(rs).takeWhile(_.next()).map(row).toList
        }
      }

    def scalar(sql: String, params: Any*): Long = query(sql, params*)(_.getLong(1)).head

    def transaction(block: => Unit): Unit =
      db.setAutoCommit(false)
      try
        block
        db.commit()
      catch
        case e: Exception =>
          db.rollback()
          throw e
      finally db.setAutoCommit(true)
