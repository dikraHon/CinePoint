package com.app.cinepoint.core.ui.util

import java.util.Locale

fun formatRating(value: Double): String = String.format(Locale.US, "%.1f", value)
