package com.phishlens;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AnalyzeServlet extends HttpServlet {
    private final URLAnalyzer analyzer = new URLAnalyzer();
    private final PhishingDAO phishingDAO = new PhishingDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        request.setCharacterEncoding("UTF-8");
        String url = request.getParameter("url");

        try {
            URLAnalyzer.AnalysisResult result = analyzer.analyze(url);
            int reportId = phishingDAO.saveReport(url.trim(), result.getThreatType(), result.getRiskScore(), result.getReason());

            String json = "{"
                    + "\"id\":" + reportId + ","
                    + "\"threatType\":\"" + escapeJson(result.getThreatType()) + "\","
                    + "\"riskScore\":" + result.getRiskScore() + ","
                    + "\"reason\":\"" + escapeJson(result.getReason()) + "\""
                    + "}";

            response.getWriter().write(json);
        } catch (IllegalArgumentException ex) {
            response.setStatus(400);
            response.getWriter().write("{\"message\":\"Enter a valid HTTP or HTTPS URL up to 1000 characters.\"}");
        } catch (Exception ex) {
            log("Could not store scan", ex);
            response.setStatus(503);
            response.getWriter().write("{\"message\":\"Scan storage unavailable. Try again later.\"}");
        }
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
