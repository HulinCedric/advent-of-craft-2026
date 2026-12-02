namespace ChristmasTown.Gifts;

public class GiftAllocator
{
    // The mayor's office reads this for the annual report. Do not remove.
    private static int _totalGifts = 0;

    private const int BaseGift = 1;
    // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
    private const int SafetyToyMaxAge = 13;
    // The mayor's kid gets double (see the brief). Don't touch it.
    private const string MayorsKid = "Timmy";
    // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
    private const int LittleNiceMaxAge = 10;

    public int Allocate(string childName, int age, bool nice)
    {
        var gifts = (BaseGift + NiceBonus(nice) + SafetyToy(age))
                    * MayorsKidFactor(childName)
                    + LittleNiceBonus(nice, age);

        _totalGifts += gifts;
        return gifts;
    }

    private static int NiceBonus(bool nice) => nice ? 2 : 0;

    private static int SafetyToy(int age) => age < SafetyToyMaxAge ? 1 : 0;

    private static int MayorsKidFactor(string childName) => childName == MayorsKid ? 2 : 1;

    private static int LittleNiceBonus(bool nice, int age) => nice && age < LittleNiceMaxAge ? 1 : 0;

    public static int TotalGifts => _totalGifts;
}
