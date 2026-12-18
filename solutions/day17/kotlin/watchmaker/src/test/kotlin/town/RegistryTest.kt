package town

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import town.registry.Settings
import town.registry.StationRegistry

class RegistryTest {
    @Test
    fun `every station has a profile`() {
        val registry = StationRegistry.load()
        Station.entries.forEach { assertNotNull(registry.profile(it), it.name) }
    }

    @Test
    fun `stations are found by telegraph code`() {
        assertEquals(Station.RESERVOIR, StationRegistry.load().byCode("RE"))
    }

    @Test
    fun `settings are read from the classpath`() {
        assertFalse(Settings.load().flag("telegraph.enabled"))
    }
}
