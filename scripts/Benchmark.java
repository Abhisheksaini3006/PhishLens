import com.phishlens.URLAnalyzer;

/** Illustrative synthetic examples only. Not a real-world accuracy estimate. */
public class Benchmark {
    public static void main(String[] args) {
        String[][] examples = {
            {"benign", "https://example.com/about"},
            {"benign", "https://example.org/login"},
            {"benign", "https://bank.example/account"},
            {"benign", "https://example.net/secure/verify"},
            {"benign", "https://example.com/docs"},
            {"phishing", "http://192.0.2.1/update-password"},
            {"phishing", "http://verify-account.example/login"},
            {"phishing", "https://secure-bank.example.net/verify/account"},
            {"phishing", "https://example.org/notice"},
            {"phishing", "https://example.net/session"}
        };
        URLAnalyzer analyzer = new URLAnalyzer();
        int tp = 0, tn = 0, fp = 0, fn = 0;
        for (String[] example : examples) {
            boolean actual = example[0].equals("phishing");
            boolean flagged = analyzer.analyze(example[1]).getThreatType().equals("PHISHING");
            if (actual && flagged) tp++;
            else if (actual) fn++;
            else if (flagged) fp++;
            else tn++;
        }
        System.out.printf("Synthetic examples: %d%nTP=%d TN=%d FP=%d FN=%d%n", examples.length, tp, tn, fp, fn);
        System.out.println("Illustrative labels only; this is not a validated phishing dataset.");
    }
}
