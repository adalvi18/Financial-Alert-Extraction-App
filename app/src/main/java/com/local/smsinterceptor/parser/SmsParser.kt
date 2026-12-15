package com.local.smsinterceptor.parser

import com.local.smsinterceptor.data.RegexRule
import java.util.regex.Pattern

data class ParsedTransaction(
    val merchant: String?,
    val amount: Double?,
    val date: String?,
    val matchedRuleName: String?,
    val isBill: Boolean
)

object SmsParser {
    fun parse(body: String, activeRules: List<RegexRule>): ParsedTransaction? {
        for (rule in activeRules) {
            try {
                val pattern = Pattern.compile(rule.pattern)
                val matcher = pattern.matcher(body)
                if (matcher.find()) {
                    var amount: Double? = null
                    var merchant: String? = null
                    var date: String? = null

                    // Extract Amount
                    if (rule.amountGroup > 0 && rule.amountGroup <= matcher.groupCount()) {
                        val amtStr = matcher.group(rule.amountGroup)
                        if (amtStr != null) {
                            // Strip commas and trim
                            val cleanedAmt = amtStr.replace(",", "").trim()
                            amount = cleanedAmt.toDoubleOrNull()
                        }
                    }

                    // Extract Merchant
                    if (rule.merchantGroup > 0 && rule.merchantGroup <= matcher.groupCount()) {
                        merchant = matcher.group(rule.merchantGroup)?.trim()
                    }

                    // Extract Date
                    if (rule.dateGroup > 0 && rule.dateGroup <= matcher.groupCount()) {
                        date = matcher.group(rule.dateGroup)?.trim()
                    }

                    return ParsedTransaction(
                        merchant = merchant,
                        amount = amount,
                        date = date,
                        matchedRuleName = rule.name,
                        isBill = rule.isBillRule
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }
}
