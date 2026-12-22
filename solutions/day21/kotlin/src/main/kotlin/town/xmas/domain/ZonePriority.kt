package town.xmas.domain

enum class ZonePriority(val value: Int) {
    NonEssential(0),
    RepairWorkshop(1);

    companion object {
        fun fromValue(value: Int): ZonePriority =
            entries.firstOrNull { it.value == value } ?: NonEssential
    }
}
