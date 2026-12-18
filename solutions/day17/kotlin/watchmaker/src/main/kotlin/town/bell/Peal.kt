package town.bell

data class Peal(val tower: String, val pattern: String, val rounds: Int) {
    fun score(): String = List(rounds) { pattern }.joinToString(" ")
}
