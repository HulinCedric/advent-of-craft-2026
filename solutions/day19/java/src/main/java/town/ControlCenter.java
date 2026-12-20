package town;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import io.javalin.http.staticfiles.Location;

import java.util.List;
import java.util.Map;

public class ControlCenter {

    record SystemView(String id, String name, String status, String notes) {}

    record NotesUpdate(String text) {}

    private final TownArchive archive;

    private ControlCenter(TownArchive archive) {
        this.archive = archive;
    }

    public static void main(String[] args) throws InterruptedException {
        boolean dev = List.of(args).contains("--dev");
        Javalin server = start(Integer.parseInt(System.getenv().getOrDefault("PORT", "3000")), dev);
        System.out.printf("Control Center on http://localhost:%d%s%n", server.port(), dev ? " (dev)" : "");
        Thread.currentThread().join();
    }

    public static Javalin start(int port, boolean dev) {
        // In dev the archive index is built up front, so the first save doesn't keep us waiting.
        ControlCenter controlCenter = new ControlCenter(new TownArchive(dev));
        return Javalin.create(config -> {
            config.startup.showJavalinBanner = false;
            config.staticFiles.add("public", Location.EXTERNAL);
            config.routes.get("/api/systems", controlCenter::listSystems);
            config.routes.put("/api/systems/{id}/notes", controlCenter::saveNotes);
        }).start(port);
    }

    private void listSystems(Context ctx) {
        ctx.json(TownSystem.ALL.stream()
                .map(system -> new SystemView(system.id(), system.name(), system.status(), archive.notesOf(system.id())))
                .toList());
    }

    private void saveNotes(Context ctx) throws InterruptedException {
        String systemId = ctx.pathParam("id");
        NotesUpdate update = ctx.bodyAsClass(NotesUpdate.class);
        if (TownSystem.ALL.stream().noneMatch(system -> system.id().equals(systemId))) {
            throw new NotFoundResponse("unknown system");
        }
        archive.write(systemId, update.text());
        ctx.json(Map.of("saved", true));
    }
}
