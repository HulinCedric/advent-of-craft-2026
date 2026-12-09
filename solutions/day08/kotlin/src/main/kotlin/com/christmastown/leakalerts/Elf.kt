package com.christmastown.leakalerts

data class Elf(val name: String, val shift: Int) {

    val isOnNightShift: Boolean
        get() = shift in NIGHT_SHIFTS

    private companion object {
        val NIGHT_SHIFTS = setOf(3, 4)
    }
}
