package town

import com.microsoft.playwright.Playwright
import com.microsoft.playwright.junit.Options
import com.microsoft.playwright.junit.OptionsFactory
import kotlinx.coroutines.runBlocking
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Path

private val ci = System.getenv("CI") != null

private val baseUrl = startServer()

class PlaywrightConfig : OptionsFactory {
    override fun getOptions(): Options = Options()
        .setBaseUrl(baseUrl)
        .setBrowserName("chromium")
        .setTrace(Options.Trace.RETAIN_ON_FAILURE)
        .setOutputDir(Path.of("build", "test-results", "playwright"))
        // Without this, Playwright downloads its three browsers (hundreds of MB) on the first run.
        .setPlaywrightCreateOptions(
            Playwright.CreateOptions().setEnv(mapOf("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD" to "1")),
        )
}

private fun startServer(): String {
    // CI tests what we ship; locally the dev server is quicker to work with.
    val server = controlCenter(port = 0, dev = !ci).start()
    val port = runBlocking { server.engine.resolvedConnectors().first().port }
    return "http://localhost:$port".also(::loadServerClasses)
}

/** A JVM loads its classes on the first requests: get that over with before the browser opens. */
private fun loadServerClasses(url: String) {
    val unknownSystem = HttpRequest.newBuilder(URI.create("$url/api/systems/none/notes"))
        .header("content-type", "application/json")
        .PUT(HttpRequest.BodyPublishers.ofString("""{"text":""}"""))
        .build()
    HttpClient.newHttpClient().use { it.send(unknownSystem, HttpResponse.BodyHandlers.discarding()) }
}
