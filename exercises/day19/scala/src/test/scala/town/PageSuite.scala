package town

import com.microsoft.playwright.*
import munit.{FunSuite, Location}

import scala.jdk.CollectionConverters.*
import scala.util.Try

/** Opens a page on the Control Center for each test, and records its trace when the config asks for it. */
abstract class PageSuite extends FunSuite:
  private lazy val playwright = Playwright.create(
    // Without this, Playwright downloads its three browsers (hundreds of MB) on the first run.
    Playwright.CreateOptions().setEnv(Map("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD" -> "1").asJava)
  )
  private lazy val browser = playwright.chromium().launch()

  override def afterAll(): Unit = playwright.close()

  def pageTest(name: String)(body: Page => Unit)(using Location): Unit =
    test(name) {
      val context = browser.newContext(Browser.NewContextOptions().setBaseURL(ControlCenterServer.url))
      try
        startTrace(context)
        val result = Try(body(context.newPage()))
        stopTrace(context, name, failed = result.isFailure)
        result.get
      finally context.close()
    }

  private def startTrace(context: BrowserContext): Unit =
    if PlaywrightConfig.trace != Trace.Off then
      context.tracing().start(Tracing.StartOptions().setScreenshots(true).setSnapshots(true))

  private def stopTrace(context: BrowserContext, name: String, failed: Boolean): Unit =
    val keep = PlaywrightConfig.trace match
      case Trace.Off             => false
      case Trace.On              => true
      case Trace.RetainOnFailure => failed
    if keep then
      val folder = name.replaceAll("[^A-Za-z0-9]+", "-")
      context.tracing().stop(Tracing.StopOptions().setPath(PlaywrightConfig.outputDir.resolve(folder).resolve("trace.zip")))
