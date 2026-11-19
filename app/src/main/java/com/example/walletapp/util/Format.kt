package com.example.walletapp.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Format {

    fun money(cents: Long, withSign: Boolean = false): String {
        val abs = kotlin.math.abs(cents)
        val whole = abs / 100
        val frac = abs % 100
        val sign = when {
            cents < 0 -> "-"
            withSign -> "+"
            else -> ""
        }
        return "$sign$$whole.${frac.toString().padStart(2, '0')}"
    }

    fun shortMoney(cents: Long): String {
        val abs = kotlin.math.abs(cents)
        val dollars = abs / 100.0
        return when {
            dollars >= 1000 -> "$${"%.1f".format(dollars / 1000)}k"
            else -> "$${dollars.toInt()}"
        }
    }

    fun timeOf(timestamp: Long): String =
        SimpleDateFormat("h:mm a", Locale.US).format(Date(timestamp))

    fun dateOf(timestamp: Long): String =
        SimpleDateFormat("MMM d", Locale.US).format(Date(timestamp))

    fun fullDate(timestamp: Long): String =
        SimpleDateFormat("EEE, MMM d · h:mm a", Locale.US).format(Date(timestamp))

    fun dayLabel(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val dayMs = 24L * 60 * 60 * 1000
        val today = now / dayMs
        val that = timestamp / dayMs
        return when (that) {
            today -> "Today"
            today - 1 -> "Yesterday"
            else -> SimpleDateFormat("EEE", Locale.US).format(Date(timestamp))
        }
    }

    fun monthYear(timestamp: Long): String =
        SimpleDateFormat("MMMM yyyy", Locale.US).format(Date(timestamp))
}
