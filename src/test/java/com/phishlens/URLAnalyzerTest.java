package com.phishlens;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

class URLAnalyzerTest {
    private final URLAnalyzer analyzer = new URLAnalyzer();

    @ParameterizedTest
    @CsvSource({
        "https://example.com/about, 0, SAFE",
        "https://example.com/Login/login, 8, SAFE",
        "http://192.0.2.1/update-password, 56, PHISHING",
        "http://secure-bank-login.example.net/verify/account, 55, PHISHING",
        "https://example.com/@login-bank-update, 44, SAFE",
        "https://user@192.0.2.1/, 45, PHISHING",
        "http://a.b.c.example.com/login-verify-secure-account-update-bank-password-free-gift, 100, PHISHING"
    })
    void scores(String url, int score, String label) {
        var result = analyzer.analyze(url);
        assertEquals(score, result.getRiskScore());
        assertEquals(label, result.getThreatType());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "bad url", "example.com", "https:/path", "ftp://example.com", "http://example.com:99999"})
    void rejectsInvalidInput(String input) {
        assertThrows(IllegalArgumentException.class, () -> analyzer.analyze(input));
    }

    @Test
    void lengthLimits() {
        String url = "https://example.com/";
        assertEquals(0, analyzer.analyze(url + "a".repeat(70)).getRiskScore());
        assertEquals(15, analyzer.analyze(url + "a".repeat(71)).getRiskScore());
        assertThrows(IllegalArgumentException.class, () -> analyzer.analyze(url + "a".repeat(981)));
    }

    @Test
    void escapesStoredText() {
        assertEquals("&lt;a&gt;&amp;&quot;&#39;", Html.text("<a>&\"'"));
    }
}
