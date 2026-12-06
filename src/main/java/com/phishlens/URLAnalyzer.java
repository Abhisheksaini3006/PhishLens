package com.phishlens;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class URLAnalyzer {
    private static final Pattern IP_ADDRESS_HOST = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}");

    public AnalysisResult analyze(String rawUrl) {
        List<String> reasons = new ArrayList<>();
        int score = 0;

        String url = rawUrl == null ? "" : rawUrl.trim();
        if (url.isEmpty() || url.length() > 1000) {
            throw new IllegalArgumentException("Expected 1 to 1000 characters");
        }
        URI uri = URI.create(url);
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (host == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                || uri.getPort() > 65535) {
            throw new IllegalArgumentException("Expected HTTP(S) URL with host");
        }
        String lowerUrl = url.toLowerCase(Locale.ROOT);

        if (scheme.equalsIgnoreCase("http")) {
            score += 15;
            reasons.add("URL does not use HTTPS");
        }
        if (IP_ADDRESS_HOST.matcher(host).matches()) {
            score += 25;
            reasons.add("URL uses an IP address instead of a domain");
        }
        if (host.split("\\.").length > 4) {
            score += 15;
            reasons.add("URL has too many subdomains");
        }

        if (url.length() > 90) {
            score += 15;
            reasons.add("URL is unusually long");
        }

        if (lowerUrl.contains("@")) {
            score += 20;
            reasons.add("URL contains @ symbol");
        }

        String[] suspiciousWords = {"login", "verify", "secure", "account", "update", "bank", "password", "free", "gift"};
        for (String word : suspiciousWords) {
            if (lowerUrl.contains(word)) {
                score += 8;
                reasons.add("URL contains suspicious keyword: " + word);
            }
        }

        score = Math.min(score, 100);
        String threatType = score >= 45 ? "PHISHING" : "SAFE";
        String reason = reasons.isEmpty() ? "No obvious phishing indicators found." : String.join(", ", reasons);

        return new AnalysisResult(threatType, score, reason);
    }

    public static class AnalysisResult {
        private final String threatType;
        private final int riskScore;
        private final String reason;

        public AnalysisResult(String threatType, int riskScore, String reason) {
            this.threatType = threatType;
            this.riskScore = riskScore;
            this.reason = reason;
        }

        public String getThreatType() {
            return threatType;
        }

        public int getRiskScore() {
            return riskScore;
        }

        public String getReason() {
            return reason;
        }
    }
}
