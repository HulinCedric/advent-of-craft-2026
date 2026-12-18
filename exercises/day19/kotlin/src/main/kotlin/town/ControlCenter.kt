package town

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticFiles
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class SystemView(val id: String, val name: String, val status: String, val notes: String)

@Serializable
data class NotesUpdate(val text: String)

fun main(args: Array<String>) {
    val dev = "--dev" in args
    val port = System.getenv("PORT")?.toInt() ?: 3000
    println("Control Center on http://localhost:$port${if (dev) " (dev)" else ""}")
    controlCenter(port, dev).start(wait = true)
}

fun controlCenter(port: Int, dev: Boolean) =
    embeddedServer(Netty, port = port) {
        // In dev the archive index is built up front, so the first save doesn't keep us waiting.
        dashboard(TownArchive(indexed = dev))
    }

private fun Application.dashboard(archive: TownArchive) {
    install(ContentNegotiation) { json() }
    routing {
        get("/api/systems") {
            call.respond(townSystems.map { SystemView(it.id, it.name, it.status, archive.notesOf(it.id)) })
        }
        put("/api/systems/{id}/notes") {
            val update = call.receive<NotesUpdate>()
            val system = townSystems.find { it.id == call.parameters["id"] }
                ?: return@put call.respond(HttpStatusCode.NotFound, mapOf("error" to "unknown system"))
            archive.write(system.id, update.text)
            call.respond(mapOf("saved" to true))
        }
        staticFiles("/", File("public"))
    }
}
