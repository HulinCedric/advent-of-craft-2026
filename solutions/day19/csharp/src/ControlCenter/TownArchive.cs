using System.Collections.Concurrent;

namespace ControlCenter;

/// <summary>The town archive keeps Alberon's night notes. It belongs to another team; this is a local stand-in for it.</summary>
public class TownArchive(bool indexed)
{
    private static readonly TimeSpan IndexRebuild = TimeSpan.FromMilliseconds(800);

    private readonly ConcurrentDictionary<string, string> _notes = new();
    private int _indexed = indexed ? 1 : 0;

    public string NotesOf(string systemId) => _notes.GetValueOrDefault(systemId, "");

    public async Task Write(string systemId, string text)
    {
        if (Interlocked.Exchange(ref _indexed, 1) == 0)
        {
            await Task.Delay(IndexRebuild);
        }
        _notes[systemId] = text;
    }
}
