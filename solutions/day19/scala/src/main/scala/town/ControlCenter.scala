package town

import io.undertow.{Handlers, Undertow}
import io.undertow.server.handlers.resource.PathResourceManager

import java.nio.file.Path

class SystemsApi(archive: TownArchive) extends cask.MainRoutes:

  @cask.get("/api/systems")
  def listSystems() =
    ujson.Arr.from(TownSystem.all.map { system =>
      ujson.Obj(
        "id" -> system.id,
        "name" -> system.name,
        "status" -> system.status,
        "notes" -> archive.notesOf(system.id)
      )
    })

  @cask.put("/api/systems/:id/notes")
  def saveNotes(id: String, request: cask.Request): cask.Response[ujson.Value] =
    val text = ujson.read(request.text())("text").str
    if TownSystem.all.exists(_.id == id) then
      archive.write(id, text)
      cask.Response(ujson.Obj("saved" -> true))
    else cask.Response(ujson.Obj("error" -> "unknown system"), statusCode = 404)

  initialize()

object ControlCenter:
  def start(port: Int, dev: Boolean): Undertow =
    // In dev the archive index is built up front, so the first save doesn't keep us waiting.
    val api = SystemsApi(TownArchive(indexedUpFront = dev))
    val publicFiles = Handlers.resource(PathResourceManager(Path.of("public")))
    val server = Undertow.builder
      .addHttpListener(port, "localhost")
      .setHandler(Handlers.path(publicFiles).addPrefixPath("/api", api.defaultHandler))
      .build()
    server.start()
    server

  def main(args: Array[String]): Unit =
    val dev = args.contains("--dev")
    val port = sys.env.get("PORT").fold(3000)(_.toInt)
    start(port, dev)
    println(s"Control Center on http://localhost:$port${if dev then " (dev)" else ""}")
