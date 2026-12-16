package town.registry;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

public final class Settings {
    private static final String FILE = "/watchmaker.properties";
    private final Properties values;

    private Settings(Properties values) {
        this.values = values;
    }

    public static Settings load() {
        var values = new Properties();
        try (InputStream in = Settings.class.getResourceAsStream(FILE)) {
            if (in == null) throw new IllegalStateException("Missing " + FILE + " on the classpath");
            values.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new Settings(values);
    }

    public Duration duration(String key) {
        return Duration.parse(text(key));
    }

    public boolean flag(String key) {
        return Boolean.parseBoolean(text(key));
    }

    public int number(String key) {
        return Integer.parseInt(text(key));
    }

    public String text(String key) {
        String value = values.getProperty(key);
        if (value == null || value.isBlank()) throw new IllegalStateException("No setting " + key);
        return value.strip();
    }
}
