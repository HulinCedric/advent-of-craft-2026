using System.Globalization;
using System.Runtime.CompilerServices;
using System.Text;
using ChristmasTown.Payroll.Payruns;
using static ChristmasTown.Payroll.Roster;

namespace ChristmasTown.Payroll;

public class PayrollGoldenMasterTests
{
    [Fact]
    public void PayrunsKeepPayingTheSameWay()
    {
        var output = new StringBuilder();
        foreach (var week in Weeks)
        {
            Section(output, "standard", new StandardPayrun(), week, Everyone);
            Section(output, "night shift", new NightShiftPayrun(), week, Everyone);
            Section(output, "peak season", new PeakSeasonPayrun(), week, Everyone);
            Section(output, "overtime", new OvertimePayrun(), week, Everyone);
        }
        Verify(output.ToString());
    }

    private static void Section(StringBuilder output, string title, IPayrun payrun, Week week, IEnumerable<Elf> elves)
    {
        output.Append("# ").Append(title).Append(", ").Append(week).Append('\n');
        foreach (var elf in elves)
        {
            output.Append(elf.Id).Append(' ').Append(Render(payrun, elf, week)).Append('\n');
        }
    }

    private static string Render(IPayrun payrun, Elf elf, Week week)
    {
        try
        {
            var pay = payrun.Run(elf, week);
            return string.Create(CultureInfo.InvariantCulture, $"{pay.Kind} {pay.Amount:R}");
        }
        catch (Exception refused)
        {
            return $"REFUSED {refused.GetType().Name}: {refused.Message}";
        }
    }

    private static void Verify(string actual, [CallerFilePath] string testFile = "")
    {
        var directory = Path.GetDirectoryName(testFile)!;
        var approvedFile = Path.Combine(directory, "payroll.approved.txt");
        var receivedFile = Path.Combine(directory, "payroll.received.txt");
        if (!File.Exists(approvedFile))
        {
            File.WriteAllText(receivedFile, actual, Encoding.UTF8);
            Assert.Fail($"No approved file yet. Review {receivedFile} and rename it to {approvedFile}");
        }
        var approved = File.ReadAllText(approvedFile, Encoding.UTF8).Replace("\r\n", "\n");
        if (approved != actual)
        {
            File.WriteAllText(receivedFile, actual, Encoding.UTF8);
        }
        else
        {
            File.Delete(receivedFile);
        }
        Assert.Equal(approved, actual);
    }
}
