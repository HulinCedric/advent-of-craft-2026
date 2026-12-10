package xmastown.delivery

import java.nio.file.Path
import java.time.LocalDate
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.fail

class DeliveryNightTest {

    @Test
    fun `pins the deliveries of the night`() {
        val ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
        val planner = DeliveryPlanner(ledger)
        val report = StringBuilder()
        var number = 0

        for (digital in listOf(false, true)) {
            for (weight in WEIGHTS) {
                for (destination in destinations()) {
                    val gift = Gift("G%03d".format(++number), "Gift", weight, digital)
                    val before = ledger.lines().size
                    planner.chooseDeliveryMethod(gift, destination)
                    val codes = ledger.lines().drop(before).joinToString(",") { it.split(";")[2] }
                    report.append("${gift.id} digital=${capitalized(digital)} weight=$weight -> ${describe(destination)} : $codes\n")
                }
            }
        }
        report.append(ledger.countByCode().entries.joinToString(", ") { "${it.key}=${it.value}" }).append('\n')

        verify(report.toString())
    }

    private fun destinations(): List<Destination?> =
        listOf(null) + DISTANCES.flatMap { distance ->
            WATERS.map { (sea, ocean) -> Destination("City", distance, sea, ocean) }
        }

    private fun describe(destination: Destination?): String {
        if (destination == null) return "nowhere"
        return "${destination.distanceKm}km sea=${capitalized(destination.crossesSea)} ocean=${capitalized(destination.crossesOcean)}"
    }

    private fun capitalized(value: Boolean) = if (value) "True" else "False"

    private fun verify(received: String) {
        val approved = if (APPROVED.exists()) APPROVED.readText() else ""
        if (approved != received) {
            RECEIVED.writeText(received)
            fail("The night changed: compare $RECEIVED with $APPROVED")
        }
        RECEIVED.deleteIfExists()
    }

    private companion object {
        val FOLDER: Path = Path.of("src/test/kotlin/xmastown/delivery")
        val APPROVED: Path = FOLDER.resolve("DeliveryNightTest.approved.txt")
        val RECEIVED: Path = FOLDER.resolve("DeliveryNightTest.received.txt")

        val WEIGHTS = listOf(0, 600, 999, 1000, 1200, 30000, 30001)
        val DISTANCES = listOf(120, 499, 500, 501, 4200)
        val WATERS = listOf(false to false, true to false, false to true, true to true)
    }
}
