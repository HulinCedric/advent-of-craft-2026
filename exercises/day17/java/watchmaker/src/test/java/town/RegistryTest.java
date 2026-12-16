package town;

import org.junit.jupiter.api.Test;
import town.registry.Settings;
import town.registry.StationRegistry;
import static org.junit.jupiter.api.Assertions.*;

class RegistryTest {
    @Test void every_station_has_a_profile() {
        var registry = StationRegistry.load();
        for (Station station : Station.values()) {
            assertNotNull(registry.profile(station), station.name());
        }
    }

    @Test void stations_are_found_by_telegraph_code() {
        assertEquals(Station.RESERVOIR, StationRegistry.load().byCode("RE").orElseThrow());
    }

    @Test void settings_are_read_from_the_classpath() {
        assertFalse(Settings.load().flag("telegraph.enabled"));
    }
}
