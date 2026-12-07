package com.christmastown.leakalerts

import java.time.Instant

data class Alert(val elf: String, val level: Int, val at: Instant)
