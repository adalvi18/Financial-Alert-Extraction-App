package com.local.smsinterceptor.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    /**
     * Parses a raw date string extracted from an SMS into a java.util.Date object.
     * Attempts various common Indian bank date formats.
     * If the year is omitted in the format, it intelligently assumes the current year,
     * or the previous year if the date is heavily in the future.
     */
    fun parseSmsDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null

        val cleanDateStr = dateStr.trim().replace(Regex("""\s+"""), " ")

        // Common formats seen in SMS
        val formatsWithYear = listOf(
            "dd-MM-yyyy",
            "dd/MM/yyyy",
            "yyyy-MM-dd",
            "dd MMM yyyy",
            "dd MMM, yyyy"
        )

        val formatsWithoutYear = listOf(
            "dd MMM",
            "dd-MM",
            "dd/MM"
        )

        for (format in formatsWithYear) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                sdf.isLenient = false
                val parsed = sdf.parse(cleanDateStr)
                if (parsed != null) return parsed
            } catch (e: Exception) {
                // Ignore and try next
            }
        }

        for (format in formatsWithoutYear) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                sdf.isLenient = false
                val parsed = sdf.parse(cleanDateStr)
                if (parsed != null) {
                    val calendar = Calendar.getInstance()
                    val currentYear = calendar.get(Calendar.YEAR)
                    
                    calendar.time = parsed
                    calendar.set(Calendar.YEAR, currentYear)
                    
                    // If the parsed date is more than 3 months in the future, 
                    // it is highly likely it was actually from late last year.
                    // (e.g. we are in Jan 2026, parsing "25 Nov" defaults to Nov 2026, 
                    // but it should be Nov 2025).
                    val now = Calendar.getInstance()
                    now.add(Calendar.MONTH, 3)
                    
                    if (calendar.after(now)) {
                        calendar.add(Calendar.YEAR, -1)
                    }
                    
                    return calendar.time
                }
            } catch (e: Exception) {
                // Ignore and try next
            }
        }

        return null
    }

    /**
     * Returns the number of days a given date is overdue.
     * If the date is in the future, returns a negative number.
     * If parsing fails, returns null.
     */
    fun getDaysOverdue(dueDateStr: String?): Int? {
        val parsedDate = parseSmsDate(dueDateStr) ?: return null
        
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val due = Calendar.getInstance().apply {
            time = parsedDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val diffMillis = today.timeInMillis - due.timeInMillis
        return (diffMillis / (1000 * 60 * 60 * 24)).toInt()
    }
}
