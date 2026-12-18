package town.desk

class Roster {
    var clerk: String? = null
        private set

    fun handOverTo(name: String) {
        clerk = name
    }

    fun standDown() {
        clerk = null
    }

    val deskEmpty: Boolean get() = clerk == null
}
