namespace Town.Registry;

internal static class Resources
{
    public static string? Read(string name)
    {
        using var stream = typeof(Resources).Assembly.GetManifestResourceStream(name.TrimStart('/'));
        if (stream is null) return null;
        using var reader = new StreamReader(stream);
        return reader.ReadToEnd();
    }

    public static IEnumerable<string> Lines(string text) =>
        text.Split('\n').Select(line => line.TrimEnd('\r'));
}
