package com.gymtracker.app.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Small date helpers. Uses java.util only, so it works on minSdk 24 without desugaring. */
object DateUtils {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    fun startOfDay(millis: Long): Long =
        Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun startOfToday(): Long = startOfDay(System.currentTimeMillis())

    /** Index of the weekday with Monday = 0 ... Sunday = 6. */
    fun dayIndexMondayFirst(millis: Long): Int {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        return (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    /** Local midnight of this week's Monday. */
    fun startOfWeek(): Long {
        val today = startOfToday()
        val calendar = Calendar.getInstance().apply { timeInMillis = today }
        calendar.add(Calendar.DAY_OF_YEAR, -dayIndexMondayFirst(today))
        return calendar.timeInMillis
    }

    /** Today's local date expressed as UTC-midnight millis (the format used for weight records). */
    fun todayAsUtcMidnight(): Long {
        val local = Calendar.getInstance()
        return Calendar.getInstance(utc).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    fun formatUtcDate(millis: Long): String = utcFormat("dd MMM yyyy").format(Date(millis))

    fun formatUtcShortDate(millis: Long): String = utcFormat("dd MMM").format(Date(millis))

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("EEE, dd MMM yyyy · h:mm a", Locale.getDefault()).format(Date(millis))

    fun formatHeaderDate(): String =
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())

    fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun formatDuration(seconds: Long): String {
        val minutes = seconds / 60
        return when {
            seconds < 60 -> "<1 min"
            minutes < 60 -> "$minutes min"
            else -> "${minutes / 60}h ${(minutes % 60).toString().padStart(2, '0')}m"
        }
    }

    private fun utcFormat(pattern: String) =
        SimpleDateFormat(pattern, Locale.getDefault()).apply { timeZone = utc }
}
