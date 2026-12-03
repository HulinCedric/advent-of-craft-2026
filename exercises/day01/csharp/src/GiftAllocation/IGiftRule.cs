namespace ChristmasTown.Gifts;

public interface IGiftRule
{
    int ApplyTo(int gifts, Child child);
}
