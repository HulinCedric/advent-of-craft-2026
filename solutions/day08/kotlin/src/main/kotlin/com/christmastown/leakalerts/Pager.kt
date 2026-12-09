package com.christmastown.leakalerts

fun interface Pager {
    fun send(apiKey: String, alert: Alert)
}
