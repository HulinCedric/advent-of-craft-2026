package town.history

import java.io.PrintStream

object LedgerExport {
    fun write(ledger: List<Alarm>, out: PrintStream) {
        out.println("station,opened,level,red_since,signed,signed_until,closed")
        ledger.forEach { alarm ->
            out.println(
                listOf(
                    alarm.station.name,
                    alarm.openedAt.toString(),
                    alarm.level.name,
                    alarm.redSince?.toString().orEmpty(),
                    alarm.signature?.at?.toString().orEmpty(),
                    alarm.signature?.until?.toString().orEmpty(),
                    alarm.closedAt?.toString().orEmpty(),
                ).joinToString(","),
            )
        }
    }
}
