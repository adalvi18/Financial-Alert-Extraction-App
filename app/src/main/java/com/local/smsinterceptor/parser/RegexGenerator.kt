package com.local.smsinterceptor.parser

import java.util.regex.Pattern

object RegexGenerator {
    /**
     * Generates a robust regex pattern based on layman trigger words.
     * 
     * For Transactions, Group 1 = Amount, Group 2 = Merchant, Group 3 = Date
     * For Bills, Group 1 = Card/Merchant, Group 2 = Amount, Group 3 = Date
     */
    fun generatePattern(triggerWords: String, isBillRule: Boolean): String {
        val words = triggerWords.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val joinedWords = if (words.isNotEmpty()) {
            words.joinToString("|") { "\\b${Pattern.quote(it)}\\b" }
        } else {
            "\\b\\w+\\b" // Fallback if empty
        }

        return if (isBillRule) {
            // Expected format: ... [trigger] ... [amount] ... [date]
            "(?i)(?:$joinedWords).*?(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*).*?(\\d{2}[-/ \\.]\\w{3,}[-/ \\.]?\\d{0,4}|\\d{2}[-/ \\.]\\d{2}[-/ \\.]?\\d{0,4})"
        } else {
            // Expected format: ... [trigger] ... [amount] ... [merchant] ... [date]
            "(?i)(?:$joinedWords).*?(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*)\\b.*?(?:\\bat\\b|\\bto\\b|\\btowards\\b|\\binfo\\b\\s*\\:?|\\bmerchant\\b\\s*\\:?)\\s+([a-zA-Z0-9\\s\\.\\-\\*@&]+?)\\s+(?:on|date|ref|val|via|\\bav\\b|\\bavl\\b|\\bavail\\b|\\bbalance\\b).*?(\\d{2}[-/]\\d{2}[-/]\\d{2,4}|\\d{4}[-/]\\d{2}[-/]\\d{2})"
        }
    }

    fun getAmountGroup(isBillRule: Boolean): Int = 1
    fun getMerchantGroup(isBillRule: Boolean): Int = if (isBillRule) -1 else 2
    fun getDateGroup(isBillRule: Boolean): Int = if (isBillRule) 2 else 3
}
