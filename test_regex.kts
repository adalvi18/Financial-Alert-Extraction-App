import java.util.regex.Pattern

fun main() {
    val triggers = listOf(
        "spent, debited, charged, paid, transacted",
        "sent, paid, to",
        "txn, transaction, at"
    )

    val input1 = "Your statement for credit card ending in 4455 is generated. Total Due is Rs. 15,400.50. Minimum Amount Due is Rs. 500. Due Date is 18-06-2026. Please pay on time to avoid late fees."
    val input2 = "Alert: Statement for card ending 1234 is generated. Total Due Rs 1200. Due Date: 16-06-2026."

    for (triggerStr in triggers) {
        val words = triggerStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val joinedWords = words.joinToString("|") { "\\b${Pattern.quote(it)}\\b" }
        val patternStr = "(?i)(?:$joinedWords).*?(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*)\\b.*?([a-zA-Z0-9\\s\\.\\-\\*@]+?)\\s+(?:on|at|date|to).*?(\\d{2}[-/]\\d{2}[-/]\\d{2,4}|\\d{4}[-/]\\d{2}[-/]\\d{2})"
        val pattern = Pattern.compile(patternStr)
        
        val matcher1 = pattern.matcher(input1)
        if (matcher1.find()) {
            println("Input 1 matched trigger: $triggerStr")
            println("Amount: ${matcher1.group(1)}")
            println("Merchant: ${matcher1.group(2)}")
            println("Date: ${matcher1.group(3)}")
        }
        
        val matcher2 = pattern.matcher(input2)
        if (matcher2.find()) {
            println("Input 2 matched trigger: $triggerStr")
            println("Amount: ${matcher2.group(1)}")
            println("Merchant: ${matcher2.group(2)}")
            println("Date: ${matcher2.group(3)}")
        }
    }
}
