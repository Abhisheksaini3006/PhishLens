<%@ page import="java.util.*,com.phishlens.Html,com.phishlens.PhishingDAO" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PhishLens | Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="topbar">
    <a class="brand" href="index.jsp">PhishLens</a>
    <nav>
        <a href="index.jsp">Analyzer</a>
        <a href="dashboard.jsp">Dashboard</a>
        <a href="admin.jsp">Admin</a>
    </nav>
</header>

<main class="shell">
    <section class="page-head">
        <p class="eyebrow">Threat dashboard</p>
        <h1>URL scan activity</h1>
    </section>

    <%
        int total = 0;
        int phishing = 0;
        int safe = 0;
        int pending = 0;
        List<Map<String, String>> scans = new ArrayList<>();

        try {
            PhishingDAO dao = new PhishingDAO();
            total = dao.countAllReports();
            phishing = dao.countByThreatType("PHISHING");
            safe = dao.countByThreatType("SAFE");
            pending = dao.countByStatus("PENDING");
            scans = dao.getRecentReports(20);
        } catch (Exception ex) {
            application.log("Report query failed", ex);
            response.setStatus(503);
            request.setAttribute("dbError", true);
        }
    %>

    <% if (request.getAttribute("dbError") != null) { %>
        <div class="alert">Reports are temporarily unavailable.</div>
    <% } %>

    <section class="stats-grid">
        <article class="stat-card"><span><%= total %></span><small>Total scans</small></article>
        <article class="stat-card danger"><span><%= phishing %></span><small>Phishing</small></article>
        <article class="stat-card safe"><span><%= safe %></span><small>Low risk</small></article>
        <article class="stat-card warn"><span><%= pending %></span><small>Pending review</small></article>
    </section>

    <section class="chart-panel">
        <div class="bar-row">
            <span>Phishing</span>
            <div class="bar-track"><div class="bar danger-bar" style="width:<%= total == 0 ? 0 : (phishing * 100 / total) %>%"></div></div>
            <strong><%= phishing %></strong>
        </div>
        <div class="bar-row">
            <span>Low risk</span>
            <div class="bar-track"><div class="bar safe-bar" style="width:<%= total == 0 ? 0 : (safe * 100 / total) %>%"></div></div>
            <strong><%= safe %></strong>
        </div>
        <div class="bar-row">
            <span>Pending</span>
            <div class="bar-track"><div class="bar warn-bar" style="width:<%= total == 0 ? 0 : (pending * 100 / Math.max(total, 1)) %>%"></div></div>
            <strong><%= pending %></strong>
        </div>
    </section>

    <section class="table-panel">
        <h2>Recent scans</h2>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>URL</th>
                    <th>Type</th>
                    <th>Score</th>
                    <th>Status</th>
                    <th>Created</th>
                </tr>
                </thead>
                <tbody>
                <% for (Map<String, String> row : scans) { %>
                    <tr>
                        <td class="url-cell"><%= Html.text(row.get("url")) %></td>
                        <td><span class="badge <%= Html.text(row.get("threat_type").toLowerCase()) %>"><%= "SAFE".equals(row.get("threat_type")) ? "LOW RISK" : "FLAGGED" %></span></td>
                        <td><%= Html.text(row.get("risk_score")) %></td>
                        <td><%= Html.text(row.get("status")) %></td>
                        <td><%= Html.text(row.get("created_at")) %></td>
                    </tr>
                <% } %>
                <% if (scans.isEmpty()) { %>
                    <tr><td colspan="5" class="empty">No scans yet.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
