namespace ChristmasTown.LetterRoute;

internal sealed class Register
{
    private readonly IReadOnlyList<Child> _children;
    private readonly RunFolder _run;

    private Register(IReadOnlyList<Child> children, RunFolder run)
    {
        _children = children;
        _run = run;
    }

    public static Register Load(string file, RunFolder run) =>
        new(Csv.Rows(file).Select(r => new Child(r[0], r[1], int.Parse(r[2]), r[3])).ToList(), run);

    public Child? Find(string name, string? town) =>
        _children
            .Where(child => Names.Same(child.Name, name))
            .FirstOrDefault(child => town is null || Names.Same(child.Town, town));

    public int Lookup(string name, string? town, TextWriter output, TextWriter error)
    {
        var child = Find(name, town);
        if (child is null)
        {
            error.WriteLine("Not in the Register: " + name + (town is null ? "" : " (" + town + ")"));
            return 3;
        }
        var receipt = _run.WriteReceipt(child);
        output.WriteLine($"{child.Name} ({child.Town}, {child.Age}): {child.Status}");
        output.WriteLine("receipt: " + _run.Relative(receipt));
        return 0;
    }
}
