namespace ControlCenter.Tests;

public enum TraceMode
{
    Off,
    On,
    RetainOnFailure,
}

public static class PlaywrightConfig
{
    public static readonly TraceMode Trace = TraceMode.RetainOnFailure;

    public static readonly string OutputDir =
        Path.Combine(AppContext.BaseDirectory, "..", "..", "..", "TestResults", "playwright");
}
