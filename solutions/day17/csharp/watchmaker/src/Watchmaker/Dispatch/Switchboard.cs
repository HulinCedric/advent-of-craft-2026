namespace Town.Dispatch;

public delegate void Command(DateTimeOffset at, string operand);

public sealed class Switchboard
{
    private readonly Dictionary<string, Command> _lines = new();

    public Switchboard On(string name, Command command)
    {
        if (!_lines.TryAdd(name, command)) throw new InvalidOperationException($"Two commands named {name}");
        return this;
    }

    public void Route(DateTimeOffset at, string name, string operand)
    {
        if (!_lines.TryGetValue(name, out var command))
        {
            throw new ArgumentException($"Unknown command {name}, expected one of {string.Join(", ", Names)}");
        }
        command(at, operand);
    }

    public IEnumerable<string> Names => _lines.Keys;
}
