<%@ page import="java.util.*,com.phishlens.Html,com.phishlens.PhishingDAO" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PhishLens | Admin</title>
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
        <p class="eyebrow">Admin panel</p>
        <h1>Approve or reject reported URLs</h1>
    </section>

    <%
        try {
            PhishingDAO dao = new PhishingDAO();
            List<Map<String, String>> pendingReports = dao.getReportsByStatus("PENDING");
            request.setAttribute("pendingReports", pendingReports);
        } catch (Exception ex) {
            application.log("Report query failed", ex);
            response.setStatus(503);
            request.setAttribute("dbError", true);
        }
    %>

    <% if (request.getAttribute("dbError") != null) { %>
        <div class="alert">Reports are temporarily unavailable.</div>
    <% } %>

    <section class="table-panel">
        <h2>Pending reports</h2>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>URL</th>
                    <th>Type</th>
                    <th>Score</th>
                    <th>Reason</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <%
                    List<Map<String, String>> pendingReports =
                            (List<Map<String, String>>) request.getAttribute("pendingReports");
                    if (pendingReports != null) {
                        for (Map<String, String> row : pendingReports) {
                %>
                    <tr>
                        <td><%= Html.text(row.get("id")) %></td>
                        <td class="url-cell"><%= Html.text(row.get("url")) %></td>
                        <td><span class="badge <%= Html.text(row.get("threat_type").toLowerCase()) %>"><%= "SAFE".equals(row.get("threat_type")) ? "LOW RISK" : "FLAGGED" %></span></td>
                        <td><%= Html.text(row.get("risk_score")) %></td>
                        <td><%= Html.text(row.get("reason")) %></td>
                        <td>
                            <form class="actions" method="post" action="admin.jsp">
                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                <input type="hidden" name="id" value="<%= Html.text(row.get("id")) %>">
                                <button class="approve" name="action" value="approve">Approve</button>
                                <button class="reject" name="action" value="reject">Reject</button>
                            </form>
                        </td>
                    </tr>
                <%
                        }
                    }
                    if (pendingReports == null || pendingReports.isEmpty()) {
                %>
                    <tr><td colspan="6" class="empty">No pending reports.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
