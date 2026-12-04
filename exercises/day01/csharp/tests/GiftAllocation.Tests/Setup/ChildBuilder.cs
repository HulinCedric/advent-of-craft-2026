namespace ChristmasTown.Gifts.Tests.Setup;

public sealed class ChildBuilder
{
    private const string AnyName = "Carol";
    private const string MayorsKid = "Timmy";
    private const int OldestLittleChildAge = 9;
    private const int YoungestYoungChildAge = 10;
    private const int OldestYoungChildAge = 12;
    private const int YoungestOlderChildAge = 13;

    private string _name = AnyName;
    private readonly int _age;
    private bool _isOnNiceList;

    private ChildBuilder(int age) => _age = age;

    public static ChildBuilder ALittleChild() => new(OldestLittleChildAge);

    public static ChildBuilder TheYoungestYoungChild() => new(YoungestYoungChildAge);

    public static ChildBuilder AYoungChild() => new(OldestYoungChildAge);

    public static ChildBuilder AnOlderChild() => new(YoungestOlderChildAge);

    public ChildBuilder OnTheNiceList()
    {
        _isOnNiceList = true;
        return this;
    }

    public ChildBuilder WhoIsTheMayorsKid()
    {
        _name = MayorsKid;
        return this;
    }

    public static implicit operator Child(ChildBuilder builder) =>
        new(builder._name, builder._age, builder._isOnNiceList);
}
