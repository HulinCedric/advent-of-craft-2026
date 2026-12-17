using Reqnroll;

namespace ChristmasTown.Payroll.Acceptance;

[Binding]
public class PayrollSteps
{
    private const string Runs = "(standard|night shift|peak season|overtime)";
    private static readonly Week ChristmasWeek = new(new DateOnly(2026, 12, 21));
    private static readonly Week OrdinaryWeek = new(new DateOnly(2026, 12, 7));

    private double _rate;
    private double _loggedHours;
    private double _restHours = 12;
    private bool _worksNights;
    private bool _onCall;
    private Payout? _payout;

    [Given("a day elf paid {double} an hour who logged {double} hours")]
    public void ADayElf(double rate, double loggedHours) =>
        (_rate, _loggedHours, _worksNights) = (rate, loggedHours, false);

    [Given("a night elf paid {double} an hour who logged {double} hours")]
    public void ANightElf(double rate, double loggedHours) =>
        (_rate, _loggedHours, _worksNights) = (rate, loggedHours, true);

    [Given("the elf is on call")]
    public void TheElfIsOnCall() => _onCall = true;

    [Given("the elf had {double} hours of rest")]
    public void TheElfHadHoursOfRest(double restHours) => _restHours = restHours;

    [When($"^the {Runs} run pays the elf for Christmas week$")]
    public void TheRunPaysForChristmasWeek(string run) => PayFor(run, ChristmasWeek);

    [When($"^the {Runs} run pays the elf for an ordinary week$")]
    public void TheRunPaysForAnOrdinaryWeek(string run) => PayFor(run, OrdinaryWeek);

    [Then("the elf is paid {double}")]
    public void TheElfIsPaid(double amount) => ShouldBePaid(amount);

    [Then("the elf is paid {double} on call")]
    public void TheElfIsPaidOnCall(double amount) => Assert.Equal("ON-CALL", ShouldBePaid(amount).Kind);

    [Then("the run refuses the elf for lack of night rest")]
    public void TheRunRefusesForLackOfNightRest() => ShouldBeRefused("Not enough night rest for e99");

    [Then("the elf is refused under Article 1")]
    public void TheElfIsRefusedUnderArticle1() => ShouldBeRefused("Not enough rest for e99");

    private Pay ShouldBePaid(double amount)
    {
        var pay = Assert.IsType<Payout.Paid>(_payout).Pay;
        Assert.Equal(amount, pay.Amount, 3);
        return pay;
    }

    private void ShouldBeRefused(string reason) =>
        Assert.Equal(reason, Assert.IsType<Payout.Refused>(_payout).Reason);

    private void PayFor(string run, Week week)
    {
        var elf = new Elf("e99", "Sprig", _rate, _loggedHours, _restHours, _worksNights, _onCall);
        _payout = Payrun(run).PayoutFor(elf, week);
    }

    private static IPayrun Payrun(string name) => name switch
    {
        "standard" => new StandardPayrun(),
        "night shift" => new NightShiftPayrun(),
        "peak season" => new PeakSeasonPayrun(),
        _ => new OvertimePayrun()
    };
}
