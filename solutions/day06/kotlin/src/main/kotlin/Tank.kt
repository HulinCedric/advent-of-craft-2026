import java.math.BigDecimal

data class Tank(val capacityLitres: Int, val stockLitres: Int) {
    init {
        require(stockLitres >= 0) { "stock must not be negative: $stockLitres" }
    }

    fun litresAt(share: BigDecimal): BigDecimal = share * capacityLitres.toBigDecimal()
}
