package town;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** The town archive keeps Alberon's night notes. It belongs to another team; this is a local stand-in for it. */
public class TownArchive {

    private static final Duration INDEX_REBUILD = Duration.ofMillis(800);

    private final Map<String, String> notes = new ConcurrentHashMap<>();
    private final AtomicBoolean indexed;

    public TownArchive(boolean indexed) {
        this.indexed = new AtomicBoolean(indexed);
    }

    public String notesOf(String systemId) {
        return notes.getOrDefault(systemId, "");
    }

    public void write(String systemId, String text) throws InterruptedException {
        if (indexed.compareAndSet(false, true)) {
            Thread.sleep(INDEX_REBUILD);
        }
        notes.put(systemId, text);
    }
}
