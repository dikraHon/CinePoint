package com.app.cinepoint.core.data.util

fun interface TimeProvider {
    fun nowMillis(): Long
}
