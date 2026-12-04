namespace ChristmasTown.Gifts;

public sealed class MayorsKidDouble
{
    private const string MayorsKid = "Timmy";
    private const int Double = 2;
    private const int Unchanged = 1;

    public int FactorFor(Child child) => child.Name == MayorsKid ? Double : Unchanged;
}
