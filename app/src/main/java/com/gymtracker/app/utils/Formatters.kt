package com.gymtracker.app.utils

import java.util.Locale

/** Number formatting helpers. Locale.US keeps "." as the decimal separator everywhere. */
object Formatters {

    /** 40.0 -> "40", 72.5 -> "72.5" */
    fun kg(value: Double): String =
        if (value == value.toLong().toDouble()) value.toLong().toString()
        else String.format(Locale.US, "%.1f", value)

    /** Adds an explicit sign: +1.2 / -0.5 / 0 */
    fun signedKg(value: Double): String {
        val rounded = Math.round(value * 10) / 10.0
        return when {
            rounded > 0 -> "+" + kg(rounded)
            rounded < 0 -> kg(rounded) // already contains "-"
            else -> "0"
        }
    }
}
