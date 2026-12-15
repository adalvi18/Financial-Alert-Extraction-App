import java.util.regex.*;

public class TestRegex2 {
    public static void main(String[] args) {
        String[] triggers = {
            "spent, debited, charged, paid, transacted",
            "txn, transaction, at"
        };
        
        String input1 = "Transaction of Rs. 50.00 at Netflix Subscription on 07-06-2026 was successful. Thank you for banking with us.";
        String input2 = "Your card ending 4455 has been debited Rs. 850.50 for a purchase at Amazon India on 07-06-2026. Avail Limit: 50,000.";
        
        for (String triggerStr : triggers) {
            String[] words = triggerStr.split(",");
            StringBuilder joined = new StringBuilder();
            for (int i=0; i<words.length; i++) {
                if (i > 0) joined.append("|");
                joined.append("\\b").append(Pattern.quote(words[i].trim())).append("\\b");
            }
            
            String patternStr = "(?i)(?:" + joined.toString() + ").*?(?:rs\\.?|inr|usd|\\$)\\s*([\\d,]+\\.?\\d*)\\b.*?(?:\\bat\\b|\\bto\\b|\\btowards\\b|\\binfo\\b\\s*\\:?|\\bmerchant\\b\\s*\\:?)\\s+([a-zA-Z0-9\\s\\.\\-\\*@&]+?)\\s+(?:on|date|ref|val|via|\\bav\\b|\\bavl\\b|\\bavail\\b|\\bbalance\\b).*?(\\d{2}[-/]\\d{2}[-/]\\d{2,4}|\\d{4}[-/]\\d{2}[-/]\\d{2})";
            Pattern p = Pattern.compile(patternStr);
            
            Matcher m1 = p.matcher(input1);
            if (m1.find()) {
                System.out.println("Input 1 matched trigger: " + triggerStr);
                System.out.println("Amount: " + m1.group(1));
                System.out.println("Merchant: " + m1.group(2));
                System.out.println("Date: " + m1.group(3));
            } else {
                System.out.println("Input 1 FAILED trigger: " + triggerStr);
            }
            
            Matcher m2 = p.matcher(input2);
            if (m2.find()) {
                System.out.println("Input 2 matched trigger: " + triggerStr);
                System.out.println("Amount: " + m2.group(1));
                System.out.println("Merchant: " + m2.group(2));
                System.out.println("Date: " + m2.group(3));
            } else {
                System.out.println("Input 2 FAILED trigger: " + triggerStr);
            }
        }
    }
}
