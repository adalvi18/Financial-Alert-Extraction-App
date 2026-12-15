package com.local.smsinterceptor

import com.local.smsinterceptor.data.RegexRule
import com.local.smsinterceptor.parser.SmsParser
import org.junit.Assert.*
import org.junit.Test

class SmsParserTest {

    private val rules = listOf(
        RegexRule(
            name = "Debit/Spent Alert",
            pattern = "(?i)(?:spent|debited|charged|paid|transacted)\\s+(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*)\\b.*?\\bat\\s+([a-zA-Z0-9\\s\\.\\-\\*]+?)\\s+on\\s+(\\d{2}[-/]\\d{2}[-/]\\d{2,4}|\\d{4}[-/]\\d{2}[-/]\\d{2})",
            amountGroup = 1,
            merchantGroup = 2,
            dateGroup = 3,
            isActive = true
        ),
        RegexRule(
            name = "UPI Payment",
            pattern = "(?i)(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*)\\b.*?(?:debited|sent|paid).*?to\\s+([a-zA-Z0-9\\s\\.\\-\\*@]+?)\\s+on\\s+(\\d{2}[-/]\\d{2}[-/]\\d{2,4}|\\d{4}[-/]\\d{2}[-/]\\d{2})",
            amountGroup = 1,
            merchantGroup = 2,
            dateGroup = 3,
            isActive = true
        ),
        RegexRule(
            name = "Generic Bank Alert",
            pattern = "(?i)(?:txn|transaction)\\s+of\\s+(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*)\\s+at\\s+([a-zA-Z0-9\\s\\.\\-\\*]+?)\\s+on\\s+(\\d{2}[-/]\\d{2}[-/]\\d{2,4})",
            amountGroup = 1,
            merchantGroup = 2,
            dateGroup = 3,
            isActive = true
        )
    )

    @Test
    fun testDebitSpentParsing() {
        val sms = "Your a/c ending 1234 has been debited by Rs. 500.00 at AMAZON on 03-06-2026. Info:..."
        val result = SmsParser.parse(sms, rules)
        assertNotNull(result)
        assertEquals(500.0, result!!.amount!!, 0.0)
        assertEquals("AMAZON", result.merchant)
        assertEquals("03-06-2026", result.date)
    }

    @Test
    fun testUpiPaymentParsing() {
        val sms = "Rs 2,500.00 debited for payment sent to McDonaldStore@upi on 03-06-2026. Ref: 123456"
        val result = SmsParser.parse(sms, rules)
        assertNotNull(result)
        assertEquals(2500.0, result!!.amount!!, 0.0)
        assertEquals("McDonaldStore@upi", result.merchant)
        assertEquals("03-06-2026", result.date)
    }

    @Test
    fun testGenericTxnParsing() {
        val sms = "Transaction of USD 45.50 at STARBUCKS-COFFEE on 03/06/2026."
        val result = SmsParser.parse(sms, rules)
        assertNotNull(result)
        assertEquals(45.50, result!!.amount!!, 0.0)
        assertEquals("STARBUCKS-COFFEE", result.merchant)
        assertEquals("03/06/2026", result.date)
    }

    @Test
    fun testFailedParsing() {
        val sms = "Hey, let's catch up at Starbucks today at 5pm."
        val result = SmsParser.parse(sms, rules)
        assertNull(result)
    }
}
