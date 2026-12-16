using Town.Archive;
using Town.Registry;

namespace Town;

public class LegacyLogFormatTest
{
    private readonly LegacyLogFormat _format = new(StationRegistry.Load(), 19);

    [Fact]
    public void A_notebook_page_becomes_a_report()
    {
        string[] page = ["13/12/98 03:06:33 IN Fig", "13/12/98 03:06:38 RE-T", "13/12/98 03:07:13 SIG RE"];
        Assert.Equal(
            "1998-12-13 | RESERVOIR | 03:06:33 SHIFT Fig, 03:06:38 TRIP RESERVOIR, 03:07:13 ACK RESERVOIR | 03:08:00",
            _format.Convert(page, "RESERVOIR", "03:08:00"));
    }

    [Fact]
    public void A_converted_page_can_be_replayed()
    {
        string[] page = ["04/12/99 00:10:31 IN Plum", "04/12/99 00:10:41 SL-T"];
        Assert.Equal("RED@Plum", Report.Parse(_format.Convert(page, "SLEIGH", "00:11:00")).Replay());
    }

    [Fact]
    public void Unknown_codes_are_refused() =>
        Assert.Throws<ArgumentException>(() => _format.Convert(["04/12/99 00:10:41 XX-T"], "SLEIGH", "00:11:00"));
}
