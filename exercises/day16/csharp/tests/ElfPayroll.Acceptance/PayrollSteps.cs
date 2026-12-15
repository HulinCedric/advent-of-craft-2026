using Reqnroll;

namespace ChristmasTown.Payroll.Acceptance;

[Binding]
public class PayrollSteps
{
    private static readonly Week ChristmasWeek = new(new DateOnly(2026, 12, 21));

    private double _rate;
    private double _loggedHours;
    private bool _onCall;
    private Pay? _pay;

    [Given("a day elf paid {double} an hour who logged {double} hours")]
    public void ADayElf(double rate, double loggedHours)
    {
        _rate = rate;
        _loggedHours = loggedHours;
    }

    [Given("the elf is on call")]
    public void TheElfIsOnCall() => _onCall = true;

    [When("the standard run pays the elf for Christmas week")]
    public void TheStandardRunPaysForChristmasWeek()
    {
        var elf = new Elf("e99", "Sprig", _rate, _loggedHours, 12, false, _onCall);
        _pay = new StandardPayrun().Run(elf, ChristmasWeek);
    }

    [Then("the elf is paid {double} on call")]
    public void TheElfIsPaidOnCall(double amount)
    {
        Assert.Equal(amount, _pay!.Amount, 3);
        Assert.Equal("ON-CALL", _pay.Kind);
    }
}
