using ControlCenter;

var builder = WebApplication.CreateBuilder(new WebApplicationOptions { Args = args, WebRootPath = "public" });

// In dev the archive index is built up front, so the first save doesn't keep us waiting.
builder.Services.AddSingleton(new TownArchive(indexed: builder.Environment.IsDevelopment()));

var app = builder.Build();

app.UseDefaultFiles();
app.UseStaticFiles();

app.MapGet("/api/systems", (TownArchive archive) =>
    TownSystem.All.Select(system => new { system.Id, system.Name, system.Status, Notes = archive.NotesOf(system.Id) }));

app.MapPut("/api/systems/{id}/notes", async (string id, NotesUpdate update, TownArchive archive) =>
{
    if (TownSystem.All.All(system => system.Id != id)) return Results.NotFound(new { error = "unknown system" });
    await archive.Write(id, update.Text);
    return Results.Ok(new { saved = true });
});

app.Run();

public record NotesUpdate(string Text);
