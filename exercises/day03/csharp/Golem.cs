#:property PublishAot=false

// The Frost Golem: Alberon's simulation of the frost map. One move = one refactoring, played from this folder:
//
//   dotnet run Golem.cs look         look at the golem's size, between two moves
//   dotnet run Golem.cs play 30      play your move, with your call (the size it will leave, here 30)
//   dotnet run Golem.cs play 30 what you did    the same, saying what you did (optional, for git log)
//   dotnet run Golem.cs restart      new game: the starting code, three lives
//
// The golem's size is the total cognitive complexity of the code in src, measured by SonarAnalyzer (S3776).
// A method at 6 or more is a frost shard. The golem is back to its normal size when no shard is left.
// Playing a move runs the tests. Green: the move is kept (committed, with what it does in the message). Red, or code
// that does not compile: the simulated Great Frost cracks, the move is undone and you lose a life (the crack is kept in
// .golem, not in git). Nothing real is touched: a maintenance crew takes the moves on site afterwards.

using System.ComponentModel;
using System.Diagnostics;
using System.Text;
using System.Text.RegularExpressions;

Golem.Play(args);

static class Golem
{
    private const int Shard = 6;
    private const int Lives = 3;
    private const int BarWidth = 25;

    private const string State = ".golem";
    private const string Crack = "crack.";
    private const string Solution = "FrostGolem.sln";
    private const string MapProject = "src/XmasTown.GreatFrost";
    private static readonly string[] Code = ["src", "tests"];

    private static readonly Regex Score = new(
        @"^\s*(?<file>.+?)\((?<line>\d+),(?<column>\d+)\): warning S3776: .*? from (?<score>\d+) to",
        RegexOptions.Multiline);

    private static bool fancy;

    public static void Play(string[] args)
    {
        fancy = Console.OutputEncoding.CodePage == Encoding.UTF8.CodePage;
        if (args.Length == 0)
        {
            Usage();
            return;
        }
        if (!File.Exists(Solution) || !Directory.Exists("src"))
        {
            Say($"Run me from the exercise folder (the one with {Solution}): dotnet run Golem.cs {string.Join(" ", args)}");
            return;
        }
        if (!GitIsReady())
        {
            return;
        }
        var state = LoadState();
        if (args is ["look"])
        {
            Look(state);
        }
        else if (args is ["restart"])
        {
            Restart(state);
        }
        else if (args is ["play", var call, .. var what] && ParseCall(call) is { } size)
        {
            Move(state, size, Describe(what));
        }
        else
        {
            Usage();
        }
    }

    // ---------------------------------------------------------------- the three commands

    private static void Look(Dictionary<string, string> state)
    {
        if (MoveInProgress())
        {
            Say("You have a move in progress: the golem only shows its size between two moves.");
            Say("Make your call and play it (dotnet run Golem.cs play <size>), or undo it (git restore src tests).");
            return;
        }
        Say("Alberon's simulation. You look at the golem...");
        var run = MeasureSize();
        if (run.ToolFailed)
        {
            ExplainToolFailure(run);
            return;
        }
        if (!run.Ok)
        {
            Say("The code does not compile. Check your clone, or start a new game: dotnet run Golem.cs restart");
            PrintErrors(run);
            return;
        }
        var field = ReadField(run);
        Remember(state, field);
        Show(field, state, null);
        if (field.Normal)
        {
            Say($"     The golem is back to its normal size: no method is at {Shard} or more.");
        }
        SaveState(state);
    }

    private static void Move(Dictionary<string, string> state, int call, string what)
    {
        var lives = IntOf(state, "lives");
        if (lives == 0)
        {
            Say("Game over: the simulated Great Frost is broken. 'dotnet run Golem.cs restart' starts a new game.");
            return;
        }
        if (!MoveInProgress())
        {
            Say("Nothing has changed in src/ or tests/ since your last move. Make a move first.");
            return;
        }
        var moves = IntOf(state, "moves") + 1;
        state["moves"] = moves.ToString();
        Say($"Move {moves}, your call: {call}...");

        var tests = Dotnet("test", Solution, "--logger", "console;verbosity=normal");
        if (tests.ToolFailed)
        {
            state["moves"] = (moves - 1).ToString();
            ExplainToolFailure(tests);
            return;
        }
        if (!tests.Ok)
        {
            Revert();
            lives--;
            state["lives"] = lives.ToString();
            state[$"{Crack}{moves}"] = what == "" ? "(not described)" : what;
            Say("CRACK! The tests are red: the simulated Great Frost cracked. Your move is undone. You lose a life.");
            PrintErrors(tests);
            ShowLast(state);
            if (lives == 0)
            {
                Say("");
                Say("GAME OVER. The simulated Great Frost is broken. Good thing it was a simulation.");
                Say("Your moves are in 'git log' if you want to look back.");
                ShowCracks(state);
                Say("'dotnet run Golem.cs restart' starts a new game: the starting code, three lives.");
            }
            SaveState(state);
            return;
        }

        Commit($"frost golem: move {moves} (call {call})" + (what == "" ? "" : $": {what}"));
        var field = ReadField(MeasureSize());
        int? before = state.ContainsKey("lastSize") ? IntOf(state, "lastSize") : null;
        Remember(state, field);
        Show(field, state, before);
        JudgeCall(state, call, before, field.Size);
        if (field.Normal)
        {
            Celebrate(state);
        }
        SaveState(state);
    }

    private static void Restart(Dictionary<string, string> state)
    {
        var start = state["start"];
        Revert();
        foreach (var added in Git(["diff", "--name-only", "--diff-filter=A", start, "HEAD", "--", .. Code]).Lines)
        {
            File.Delete(Path.Combine(GitRoot(), added));
        }
        Git(["checkout", "-q", start, "--", .. Code]);
        if (MoveInProgress())
        {
            Commit("frost golem: new game");
        }
        state["lives"] = Lives.ToString();
        state["moves"] = "0";
        state["perfect"] = "0";
        state.Remove("lastSize");
        foreach (var crack in state.Keys.Where(key => key.StartsWith(Crack)).ToList())
        {
            state.Remove(crack);
        }
        SaveState(state);
        Say("New game: the starting code is back, and so are your three lives.");
        Look(state);
    }

    // ---------------------------------------------------------------- the field

    private sealed record MethodSize(string Method, int Size)
    {
        public bool IsShard => Size >= Shard;
    }

    // Every method above 0, the biggest first (a method at 0 is not reported).
    private sealed record Field(int Size, List<MethodSize> Methods)
    {
        public bool Normal => !Methods.Any(method => method.IsShard);
    }

    private static Run MeasureSize() =>
        Dotnet("build", MapProject, "--no-incremental", "-p:GolemRules=size");

    private static Field ReadField(Run run)
    {
        var size = 0;
        var methods = new List<MethodSize>();
        var seen = new HashSet<string>();
        foreach (Match score in Score.Matches(run.Out))
        {
            var file = score.Groups["file"].Value;
            var line = int.Parse(score.Groups["line"].Value);
            var column = int.Parse(score.Groups["column"].Value);
            if (!seen.Add($"{file}({line},{column})"))
            {
                continue; // the build prints each warning twice: once on the way, once in the summary
            }
            var value = int.Parse(score.Groups["score"].Value);
            size += value;
            methods.Add(new MethodSize(MethodAt(file, line, column), value));
        }
        methods.Sort((a, b) => b.Size.CompareTo(a.Size));
        return new Field(size, methods);
    }

    private static string MethodAt(string file, int line, int column)
    {
        try
        {
            var text = File.ReadLines(file).ElementAt(line - 1);
            return Regex.Match(text[(column - 1)..], @"^\w+").Value;
        }
        catch (Exception e) when (e is IOException or ArgumentException or InvalidOperationException)
        {
            return Path.GetFileName(file) + ":" + line;
        }
    }

    private static void Show(Field field, Dictionary<string, string> state, int? before)
    {
        Say(SizeLine(field.Size, state, before));
        var width = field.Methods.Select(method => method.Method.Length).DefaultIfEmpty(0).Max() + 2;
        foreach (var method in field.Methods)
        {
            var mark = method.IsShard ? (fancy ? "     ✶ " : "     + ") : "       ";
            Say(mark + (method.Method + "()").PadRight(width) + $"  {method.Size,3}" + (method.IsShard ? "   frost shard" : ""));
        }
    }

    private static string SizeLine(int size, Dictionary<string, string> state, int? before)
    {
        var max = Math.Max(1, IntOf(state, "maxSize"));
        var filled = (int)Math.Round((double)size * BarWidth / max, MidpointRounding.AwayFromZero);
        var line = new StringBuilder();
        line.Append(fancy ? "  ❄  " : "  *  ").Append("FROST GOLEM   size ")
            .Append(Repeat(fancy ? "█" : "#", filled))
            .Append(Repeat(fancy ? "░" : ".", BarWidth - filled))
            .Append($"  {size,3}");
        if (before is { } previous)
        {
            var change = size - previous;
            line.Append(change == 0 ? "      " : $"  {change.ToString("+0;-0"),4}");
        }
        line.Append("   lives ").Append(LivesLeft(IntOf(state, "lives")));
        return line.ToString();
    }

    private static void JudgeCall(Dictionary<string, string> state, int call, int? before, int size)
    {
        if (call != size)
        {
            Say($"     Your call: {call}. The size is {size}.");
        }
        else if (before is null)
        {
            Say("     Right call, but nobody saw the size before this move: look first, next time.");
        }
        else if (before == size)
        {
            Say("     Right call, but the size did not change: no perfect call.");
        }
        else
        {
            state["perfect"] = (IntOf(state, "perfect") + 1).ToString();
            Say((fancy ? "     ❄ " : "     ! ") + "PERFECT CALL!");
        }
    }

    private static void Celebrate(Dictionary<string, string> state)
    {
        var perfect = IntOf(state, "perfect");
        Say("");
        Say("IN THE SIMULATION, THE GOLEM IS BACK TO ITS NORMAL SIZE.");
        Say("Your moves are ready for the maintenance crew, who will take them on site, to the golem and the pumps.");
        Say($"You made it with {LivesLeft(IntOf(state, "lives"))} and {perfect} perfect call{(perfect == 1 ? "" : "s")}.");
        Say("Check it: 'dotnet build -c Release' is green. Then look back with 'git log': which move counted most, and why?");
        ShowCracks(state);
    }

    private static void ShowCracks(Dictionary<string, string> state)
    {
        var cracks = state.Where(entry => entry.Key.StartsWith(Crack))
            .Select(entry => (Move: int.Parse(entry.Key[Crack.Length..]), What: entry.Value))
            .OrderBy(crack => crack.Move)
            .ToList();
        if (cracks.Count == 0)
        {
            return;
        }
        Say("The moves that cracked the Great Frost (undone, so not in 'git log'):");
        foreach (var (move, what) in cracks)
        {
            Say($"     move {move}: {what}");
        }
    }

    private static void ShowLast(Dictionary<string, string> state)
    {
        Say(state.ContainsKey("lastSize")
            ? SizeLine(IntOf(state, "lastSize"), state, null)
            : "     lives " + LivesLeft(IntOf(state, "lives")));
    }

    private static string LivesLeft(int left)
    {
        var full = fancy ? "♥" : "<3 ";
        var lost = fancy ? "♡" : "-- ";
        return (Repeat(full, left) + Repeat(lost, Lives - left)).Trim();
    }

    private static void Remember(Dictionary<string, string> state, Field field)
    {
        state["lastSize"] = field.Size.ToString();
        state["maxSize"] = Math.Max(IntOf(state, "maxSize"), field.Size).ToString();
    }

    // ---------------------------------------------------------------- git, the referee

    private static bool GitIsReady()
    {
        if (!Git(["rev-parse", "--is-inside-work-tree"]).Ok)
        {
            Say("The golem needs git to keep score. In this folder: git init, git add ., git commit -m start");
            return false;
        }
        if (!Git(["rev-parse", "--verify", "-q", "HEAD"]).Ok)
        {
            Say("Commit the starting code first: git add . && git commit -m start");
            return false;
        }
        return true;
    }

    private static bool MoveInProgress() =>
        !string.IsNullOrWhiteSpace(Git(["status", "--porcelain", "--", .. Code]).Out);

    private static void Revert()
    {
        Git(["reset", "-q", "--", .. Code]);
        Git(["checkout", "-q", "HEAD", "--", .. Code]);
        Git(["clean", "-fdq", "--", .. Code]);
    }

    private static void Commit(string message)
    {
        Git(["add", "-A", "--", .. Code]);
        List<string> command = [];
        if (string.IsNullOrWhiteSpace(Git(["config", "user.email"]).Out))
        {
            command.AddRange(["-c", "user.name=Frost Golem", "-c", "user.email=golem@xmas.town"]);
        }
        command.AddRange(["commit", "-q", "--no-verify", "-m", message, "--", .. Code]);
        var run = Git([.. command]);
        if (!run.Ok)
        {
            Say("git could not commit the move:");
            Say(run.Out);
        }
    }

    private static string GitRoot() => Git(["rev-parse", "--show-toplevel"]).Out.Trim();

    private static Run Git(string[] args) => Exec("git", args);

    // ---------------------------------------------------------------- dotnet

    private static Run Dotnet(params string[] args) =>
        Exec("dotnet", [.. args, "-nologo", "-tl:off", "-v:q"]);

    private static void ExplainToolFailure(Run run)
    {
        Say("dotnet could not run (a download or a tool problem, not your move). Nothing was undone,");
        Say("no life was lost. Run 'dotnet test' once to see what is wrong, then play again.");
        PrintErrors(run);
    }

    private static void PrintErrors(Run run)
    {
        foreach (var error in Errors(run.Lines.Select(line => line.Trim()).ToList()).Distinct().Take(6))
        {
            Say("     " + error);
        }
    }

    private static IEnumerable<string> Errors(List<string> lines)
    {
        for (var i = 0; i < lines.Count; i++)
        {
            if (lines[i].Contains(": error "))
            {
                var compiler = Regex.Replace(lines[i], @"\s*\[[^\]]*proj\]$", "");
                yield return Regex.Replace(compiler, @"^.*[\\/](?=[^\\/]+\(\d+,\d+\): error )", "");
            }
            else if (lines[i].StartsWith("Failed ") && !lines[i].StartsWith("Failed!"))
            {
                yield return "Failed " + Regex.Replace(lines[i]["Failed ".Length..], @"^(\w+\.)*(?=\w+\.\w+)|\s*\[.*\]$", "");
            }
            else if (lines[i] == "Error Message:" && i + 1 < lines.Count)
            {
                yield return "  " + lines[i + 1];
            }
        }
    }

    // ---------------------------------------------------------------- plumbing

    private sealed record Run(int Exit, string Out)
    {
        public bool Ok => Exit == 0;

        public bool ToolFailed => Out.Contains("NU1301") || Out.Contains("NU1101") || Out.Contains("NU1102")
            || Out.Contains("Cannot run program");

        public IEnumerable<string> Lines =>
            Out.Split('\n').Select(line => line.TrimEnd('\r')).Where(line => !string.IsNullOrWhiteSpace(line));
    }

    private static Run Exec(string program, string[] args)
    {
        var start = new ProcessStartInfo(program)
        {
            RedirectStandardInput = true,
            RedirectStandardOutput = true,
            RedirectStandardError = true,
            StandardOutputEncoding = Encoding.UTF8,
            StandardErrorEncoding = Encoding.UTF8,
            UseShellExecute = false,
        };
        foreach (var arg in args)
        {
            start.ArgumentList.Add(arg);
        }
        start.Environment["DOTNET_CLI_UI_LANGUAGE"] = "en";
        start.Environment["DOTNET_NOLOGO"] = "1";
        start.Environment["MSBUILDDISABLENODEREUSE"] = "1";
        try
        {
            using var process = Process.Start(start)!;
            process.StandardInput.Close();
            var output = process.StandardOutput.ReadToEndAsync();
            var errors = process.StandardError.ReadToEndAsync();
            process.WaitForExit();
            return new Run(process.ExitCode, output.Result + errors.Result);
        }
        catch (Win32Exception e)
        {
            return new Run(127, $"Cannot run program {program}: {e.Message}");
        }
    }

    private static Dictionary<string, string> LoadState()
    {
        var state = new Dictionary<string, string>();
        if (File.Exists(State))
        {
            foreach (var line in File.ReadAllLines(State).Where(line => line.Contains('=') && !line.StartsWith('#')))
            {
                var at = line.IndexOf('=');
                state[line[..at].Trim()] = line[(at + 1)..].Trim();
            }
        }
        state.TryAdd("lives", Lives.ToString());
        state.TryAdd("moves", "0");
        state.TryAdd("perfect", "0");
        state.TryAdd("maxSize", "0");
        if (!state.ContainsKey("start"))
        {
            state["start"] = Git(["rev-parse", "HEAD"]).Out.Trim();
        }
        return state;
    }

    private static void SaveState(Dictionary<string, string> state)
    {
        var lines = state.Select(entry => $"{entry.Key}={entry.Value}").Prepend("# The Frost Golem: your game, on this machine only");
        File.WriteAllLines(State, lines);
    }

    private static int IntOf(Dictionary<string, string> state, string key) =>
        int.Parse(state.GetValueOrDefault(key, "0"));

    private static int? ParseCall(string arg) =>
        int.TryParse(arg, out var call) && call >= 0 ? call : null;

    // What the move does, in the player's words: one line, for the commit message and the .golem file.
    private static string Describe(string[] words) =>
        Regex.Replace(string.Join(" ", words), @"\s+", " ").Trim();

    private static string Repeat(string text, int times) => string.Concat(Enumerable.Repeat(text, Math.Max(0, times)));

    private static void Usage()
    {
        Say("The Frost Golem");
        Say("  dotnet run Golem.cs look        look at the golem's size, between two moves");
        Say("  dotnet run Golem.cs play <n> [what you did]");
        Say("                                  play your move, with your call: the size it will leave");
        Say("                                  (what you did is optional: it goes in the move's commit)");
        Say("  dotnet run Golem.cs restart     new game: the starting code, three lives");
    }

    private static void Say(string line) => Console.WriteLine(line);
}
