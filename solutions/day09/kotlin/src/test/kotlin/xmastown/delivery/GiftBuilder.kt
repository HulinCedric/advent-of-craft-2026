package xmastown.delivery

class GiftBuilder private constructor(private val isDigital: Boolean) {

    private var weightInGrams = 1200

    fun weighing(grams: Int) = apply { weightInGrams = grams }

    fun build() = Gift("G001", "Gift", weightInGrams, isDigital)

    companion object {
        fun aParcel() = GiftBuilder(isDigital = false)
        fun aDigitalGift() = GiftBuilder(isDigital = true)
    }
}
