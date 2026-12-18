using System.Net.Http.Json;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;

[assembly: AssemblyFixture(typeof(ControlCenter.Tests.ControlCenterServer))]

namespace ControlCenter.Tests;

public class ControlCenterServer : WebApplicationFactory<Program>, IAsyncLifetime
{
    private static readonly bool Ci = Environment.GetEnvironmentVariable("CI") is not null;

    public string Url => ClientOptions.BaseAddress.ToString();

    public async ValueTask InitializeAsync()
    {
        UseKestrel(0);
        StartServer();
        await CompileServerCode();
    }

    // CI tests what we ship; locally the dev server is quicker to work with.
    protected override void ConfigureWebHost(IWebHostBuilder builder) =>
        builder.UseEnvironment(Ci ? "Production" : "Development");

    /// <summary>.NET compiles its code on the first requests: get that over with before the browser opens.</summary>
    private async Task CompileServerCode()
    {
        using var client = new HttpClient { BaseAddress = ClientOptions.BaseAddress };
        await client.PutAsJsonAsync("/api/systems/none/notes", new NotesUpdate(""));
    }
}
