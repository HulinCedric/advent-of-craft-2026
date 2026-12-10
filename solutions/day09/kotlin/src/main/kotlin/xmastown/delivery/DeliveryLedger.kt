package xmastown.delivery

import java.time.LocalDate
import java.util.TreeMap

class DeliveryLedger(private val night: LocalDate) {

    private val lines = mutableListOf<String>()

    fun record(gift: Gift, code: String?) {
        if (code == null) {
            return
        }
        lines.add(night.toString() + ";" + gift.id + ";" + code)
    }

    fun lines(): List<String> {
        return lines.toList()
    }

    fun findLastCode(giftId: String): String? {
        var last: String? = null
        for (line in lines) {
            val parts = line.split(";")
            if (parts[1] == giftId) {
                last = parts[2]
            }
        }
        return last
    }

    fun countByCode(): Map<String, Int> {
        val counts = TreeMap<String, Int>()
        for (line in lines) {
            val code = line.split(";")[2]
            counts[code] = counts.getOrDefault(code, 0) + 1
        }
        return counts
    }
}
