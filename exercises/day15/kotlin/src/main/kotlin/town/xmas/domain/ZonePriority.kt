package town.xmas.domain

enum class ZonePriority(val value: Int) {
    NON_ESSENTIAL(0),
    REPAIR_WORKSHOP(1),
    ;

    companion object {
        fun fromValue(value: Int): ZonePriority =
            if (value == REPAIR_WORKSHOP.value) REPAIR_WORKSHOP else NON_ESSENTIAL
    }
}
