import java.util.regex.*;

public class TestRegex {
    public static void main(String[] args) {
        String[] triggers = {
            "spent, debited, charged, paid, transacted",
            "sent, paid, to",
            "txn, transaction, at"
        };
        
        String input1 = "Your statement for credit card ending in 4455 is generated. Total Due is Rs. 15,400.50. Minimum Amount Due is Rs. 500. Due Date is 18-06-2026. Please pay on time to avoid late fees.";
        String input2 = "Alert: Statement for card ending 1234 is generated. Total Due Rs 1200. Due Date: 16-06-2026.";
        
        for (String triggerStr : triggers) {
            String[] words = triggerStr.split(",");
            StringBuilder joined = new StringBuilder();
            for (int i=0; i<words.length; i++) {
                if (i > 0) joined.append("|");
                joined.append("\\b").append(Pattern.quote(words[i].trim())).append("\\b");
            }
            
            String patternStr = "(?i)(?:" + joined.toString() + ").*?(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*)\\b.*?([a-zA-Z0-9\\s\\.\\-\\*@]+?)\\s+(?:on|at|date|to).*?(\\d{2}[-/]\\d{2}[-/]\\d{2,4}|\\d{4}[-/]\\d{2}[-/]\\d{2})";
            Pattern p = Pattern.compile(patternStr);
            
            Matcher m1 = p.matcher(input1);
            if (m1.find()) {
                System.out.println("Input 1 matched trigger: " + triggerStr);
                System.out.println("Amount: " + m1.group(1));
                System.out.println("Merchant: " + m1.group(2));
                System.out.println("Date: " + m1.group(3));
            }
            
            Matcher m2 = p.matcher(input2);
            if (m2.find()) {
                System.out.println("Input 2 matched trigger: " + triggerStr);
                System.out.println("Amount: " + m2.group(1));
                System.out.println("Merchant: " + m2.group(2));
                System.out.println("Date: " + m2.group(3));
            }
        }
    }
}
