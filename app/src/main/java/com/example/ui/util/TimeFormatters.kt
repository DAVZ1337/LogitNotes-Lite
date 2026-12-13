package com.example.ui.util

import android.content.Context
import com.example.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeFormatters {
  private val timeFormat =
    object : ThreadLocal<SimpleDateFormat>() {
      override fun initialValue(): SimpleDateFormat =
        SimpleDateFormat("HH:mm", Locale.getDefault())
    }

  private val shortDateFormat =
    object : ThreadLocal<SimpleDateFormat>() {
      override fun initialValue(): SimpleDateFormat =
        SimpleDateFormat("d MMM", Locale.getDefault())
    }

  private val fullDateFormat =
    object : ThreadLocal<SimpleDateFormat>() {
      override fun initialValue(): SimpleDateFormat =
        SimpleDateFormat("d MMM yyyy · HH:mm", Locale.getDefault())
    }

  fun formatRelativeCompact(context: Context, timestampMillis: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestampMillis }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val sameDay =
      sameYear && now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    if (sameDay) {
      val time = timeFormat.get()?.format(Date(timestampMillis)).orEmpty()
      return context.getString(R.string.time_today, time)
    }
    now.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday =
      now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    if (yesterday) {
      val time = timeFormat.get()?.format(Date(timestampMillis)).orEmpty()
      return context.getString(R.string.time_yesterday, time)
    }
    return shortDateFormat.get()?.format(Date(timestampMillis)).orEmpty()
  }

  fun formatFull(timestampMillis: Long): String =
    fullDateFormat.get()?.format(Date(timestampMillis)).orEmpty()
}
