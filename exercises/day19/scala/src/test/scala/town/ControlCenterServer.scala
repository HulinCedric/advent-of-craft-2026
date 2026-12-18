package town

import java.net.{InetSocketAddress, URI}
import java.net.http.{HttpClient, HttpRequest, HttpResponse}

object ControlCenterServer:
  private val ci = sys.env.contains("CI")

  lazy val url: String =
    // CI tests what we ship; locally the dev server is quicker to work with.
    val server = ControlCenter.start(port = 0, dev = !ci)
    val address = server.getListenerInfo.get(0).getAddress.asInstanceOf[InetSocketAddress]
    val url = s"http://localhost:${address.getPort}"
    loadServerClasses(url)
    url

  /** A JVM loads its classes on the first requests: get that over with before the browser opens. */
  private def loadServerClasses(url: String): Unit =
    val unknownSystem = HttpRequest
      .newBuilder(URI.create(s"$url/api/systems/none/notes"))
      .header("content-type", "application/json")
      .PUT(HttpRequest.BodyPublishers.ofString("""{"text":""}"""))
      .build()
    HttpClient.newHttpClient().send(unknownSystem, HttpResponse.BodyHandlers.discarding())
