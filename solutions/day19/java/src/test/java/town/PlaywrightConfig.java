package town;

import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.Map;

public class PlaywrightConfig implements OptionsFactory {

    private static final boolean CI = System.getenv("CI") != null;

    private static final String BASE_URL = startServer();

    @Override
    public Options getOptions() {
        return new Options()
                .setBaseUrl(BASE_URL)
                .setBrowserName("chromium")
                .setTrace(Options.Trace.RETAIN_ON_FAILURE)
                .setOutputDir(Path.of("target", "test-results"))
                // Without this, Playwright downloads its three browsers (hundreds of MB) on the first run.
                .setPlaywrightCreateOptions(new Playwright.CreateOptions()
                        .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
    }

    private static String startServer() {
        // CI tests what we ship; locally the dev server is quicker to work with.
        String url = "http://localhost:" + ControlCenter.start(0, !CI).port();
        loadServerClasses(url);
        return url;
    }

    /** A JVM loads its classes on the first requests: get that over with before the browser opens. */
    private static void loadServerClasses(String url) {
        HttpRequest unknownSystem = HttpRequest.newBuilder(URI.create(url + "/api/systems/none/notes"))
                .header("content-type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString("{\"text\":\"\"}"))
                .build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            client.send(unknownSystem, HttpResponse.BodyHandlers.discarding());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
