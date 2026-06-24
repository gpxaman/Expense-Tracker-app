package com.expensetracker.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    fun getMonthYearString(year: Int, month: Int): String {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1)
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun getStartOfMonthMillis(year: Int, month: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getStartOfNextMonthMillis(year: Int, month: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.MONTH, 1)
        return cal.timeInMillis
    }

    fun getStartOfDayMillis(date: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = date
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getEndOfDayMillis(date: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = date
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun getDateLabel(date: Long): String {
        val now = Calendar.getInstance()
        val todayStart = getStartOfDayMillis(now.timeInMillis)
        val yesterdayStart = todayStart - 86400000L
        val dateStart = getStartOfDayMillis(date)

        return when (dateStart) {
            todayStart -> "Today"
            yesterdayStart -> "Yesterday"
            else -> {
                val cal = Calendar.getInstance()
                cal.timeInMillis = date
                SimpleDateFormat("MMM dd", Locale.getDefault()).format(cal.time)
            }
        }
    }

    fun formatDateForDisplay(date: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = date
        return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(cal.time)
    }

    fun getDaysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getDayOfMonth(date: Long): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = date
        return cal.get(Calendar.DAY_OF_MONTH)
    }

    fun toDateString(year: Int, month: Int, day: Int): String {
        val cal = Calendar.getInstance()
        cal.set(year, month, day)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    fun toDisplayDate(year: Int, month: Int, day: Int): String {
        val cal = Calendar.getInstance()
        cal.set(year, month, day)
        return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(cal.time)
    }
}
