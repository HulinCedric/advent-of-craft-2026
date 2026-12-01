namespace ChristmasTown.Gifts;

public sealed class MayorsKidDouble : IGiftRule
{
    private const string MayorsKid = "Timmy";
    private const int Double = 2;

    public int ApplyTo(int gifts, Child child) => child.Name == MayorsKid ? gifts * Double : gifts;
}
