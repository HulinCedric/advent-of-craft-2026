using System.Globalization;
using System.Runtime.CompilerServices;
using System.Text;

namespace ChristmasTown.Scheduling;

public class FormationGoldenMasterTests
{
    [Fact]
    public void MainPrintsTheApprovedFormation()
    {
        Verify(RunMain());
    }

    private static string RunMain()
    {
        var originalOut = Console.Out;
        var originalCulture = CultureInfo.CurrentCulture;
        var buffer = new StringWriter();
        try
        {
            CultureInfo.CurrentCulture = CultureInfo.InvariantCulture;
            Console.SetOut(buffer);
            Program.Main();
        }
        finally
        {
            Console.SetOut(originalOut);
            CultureInfo.CurrentCulture = originalCulture;
        }
        return buffer.ToString().Replace("\r\n", "\n");
    }

    private static void Verify(string received, [CallerFilePath] string testFile = "")
    {
        var directory = Path.GetDirectoryName(testFile)!;
        var approvedFile = Path.Combine(directory, "formation.approved.txt");
        var receivedFile = Path.Combine(directory, "formation.received.txt");
        var approved = File.ReadAllText(approvedFile, Encoding.UTF8).Replace("\r\n", "\n");
        if (approved != received)
        {
            File.WriteAllText(receivedFile, received, Encoding.UTF8);
        }
        else
        {
            File.Delete(receivedFile);
        }
        Assert.Equal(approved, received);
    }
}
