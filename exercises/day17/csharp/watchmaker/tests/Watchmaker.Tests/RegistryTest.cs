using Town.Registry;

namespace Town;

public class RegistryTest
{
    [Fact]
    public void Every_station_has_a_profile()
    {
        var registry = StationRegistry.Load();
        foreach (var station in Enum.GetValues<Station>())
        {
            Assert.NotNull(registry.Profile(station));
        }
    }

    [Fact]
    public void Stations_are_found_by_telegraph_code() =>
        Assert.Equal(Station.Reservoir, StationRegistry.Load().ByCode("RE"));

    [Fact]
    public void Settings_are_read_from_the_resources() =>
        Assert.False(Settings.Load().Flag("telegraph.enabled"));
}
