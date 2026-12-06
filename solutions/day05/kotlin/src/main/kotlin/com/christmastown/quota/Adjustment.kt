package com.christmastown.quota

/** A workshop's signed stock adjustment: units produced (> 0) or returned (< 0). */
data class Adjustment(val workshop: String, val units: Int)
