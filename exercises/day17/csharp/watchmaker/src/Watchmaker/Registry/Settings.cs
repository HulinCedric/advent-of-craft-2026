using System.Xml;

namespace Town.Registry;

public sealed class Settings
{
    private const string File = "watchmaker.properties";
    private readonly Dictionary<string, string> _values;

    private Settings(Dictionary<string, string> values) => _values = values;

    public static Settings Load()
    {
        var text = Resources.Read(File) ?? throw new InvalidOperationException($"Missing {File} in the resources");
        var values = new Dictionary<string, string>();
        foreach (var raw in Resources.Lines(text))
        {
            var line = raw.Trim();
            if (line.Length == 0 || line.StartsWith('#') || !line.Contains('=')) continue;
            var at = line.IndexOf('=');
            values[line[..at].Trim()] = line[(at + 1)..].Trim();
        }
        return new Settings(values);
    }

    public TimeSpan Duration(string key) => XmlConvert.ToTimeSpan(Text(key));

    public bool Flag(string key) => bool.TryParse(Text(key), out var flag) && flag;

    public int Number(string key) => int.Parse(Text(key));

    public string Text(string key) =>
        _values.TryGetValue(key, out var value) && !string.IsNullOrWhiteSpace(value)
            ? value.Trim()
            : throw new InvalidOperationException($"No setting {key}");
}
