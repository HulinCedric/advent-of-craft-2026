using Microsoft.Playwright;
using Microsoft.Playwright.Xunit.v3;

namespace ControlCenter.Tests;

/// <summary>Opens a page on the Control Center for each test, and records its trace when the config asks for it.</summary>
public abstract class ControlCenterPageTest(ControlCenterServer server) : PageTest
{
    public override BrowserNewContextOptions ContextOptions() => new() { BaseURL = server.Url };

    public override async ValueTask InitializeAsync()
    {
        await base.InitializeAsync();
        if (PlaywrightConfig.Trace != TraceMode.Off)
        {
            await Context.Tracing.StartAsync(new() { Screenshots = true, Snapshots = true });
        }
    }

    public override async ValueTask DisposeAsync()
    {
        if (PlaywrightConfig.Trace != TraceMode.Off)
        {
            await Context.Tracing.StopAsync(new() { Path = ShouldKeepTrace() ? TracePath() : null });
        }
        await base.DisposeAsync();
    }

    private static bool ShouldKeepTrace() =>
        PlaywrightConfig.Trace == TraceMode.On || TestContext.Current.TestState?.Result == TestResult.Failed;

    private static string TracePath() =>
        Path.Combine(PlaywrightConfig.OutputDir, TestContext.Current.TestMethod!.MethodName, "trace.zip");
}
