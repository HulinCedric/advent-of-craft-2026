package com.christmastown.quota

/** A workshop's signed stock adjustment: units produced (> 0) or returned (< 0). */
case class Adjustment(workshop: String, units: Int)
