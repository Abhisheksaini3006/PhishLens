package com.phishlens;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhishingDAO {
    public int saveReport(String url, String threatType, int riskScore, String reason) throws Exception {
        String sql = "INSERT INTO phishing_reports (url, threat_type, risk_score, reason, status) VALUES (?, ?, ?, ?, 'PENDING')";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, url);
            statement.setString(2, threatType);
            statement.setInt(3, riskScore);
            statement.setString(4, reason);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        return 0;
    }

    public List<Map<String, String>> getRecentReports(int limit) throws Exception {
        String sql = "SELECT id, url, threat_type, risk_score, reason, status, created_at FROM phishing_reports ORDER BY created_at DESC, id DESC LIMIT ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapReports(resultSet);
            }
        }
    }

    public List<Map<String, String>> getReportsByStatus(String status) throws Exception {
        String sql = "SELECT id, url, threat_type, risk_score, reason, status, created_at FROM phishing_reports WHERE status = ? ORDER BY created_at DESC, id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapReports(resultSet);
            }
        }
    }

    public boolean updateReportStatus(int id, String status) throws Exception {
        String sql = "UPDATE phishing_reports SET status = ? WHERE id = ? AND status = 'PENDING'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, id);
            return statement.executeUpdate() == 1;
        }
    }

    public int countAllReports() throws Exception {
        return count("SELECT COUNT(*) FROM phishing_reports", null);
    }

    public int countByThreatType(String threatType) throws Exception {
        return count("SELECT COUNT(*) FROM phishing_reports WHERE threat_type = ?", threatType);
    }

    public int countByStatus(String status) throws Exception {
        return count("SELECT COUNT(*) FROM phishing_reports WHERE status = ?", status);
    }

    private int count(String sql, String parameter) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) {
                statement.setString(1, parameter);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    private List<Map<String, String>> mapReports(ResultSet resultSet) throws SQLException {
        List<Map<String, String>> reports = new ArrayList<>();

        while (resultSet.next()) {
            Map<String, String> row = new HashMap<>();
            row.put("id", String.valueOf(resultSet.getInt("id")));
            row.put("url", resultSet.getString("url"));
            row.put("threat_type", resultSet.getString("threat_type"));
            row.put("risk_score", String.valueOf(resultSet.getInt("risk_score")));
            row.put("reason", resultSet.getString("reason"));
            row.put("status", resultSet.getString("status"));
            row.put("created_at", String.valueOf(resultSet.getTimestamp("created_at")));
            reports.add(row);
        }

        return reports;
    }
}
