<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PhishLens | URL Analyzer</title>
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
    <section class="hero">
        <div>
            <p class="eyebrow">Rule-based URL analysis</p>
            <h1>What makes this link suspicious?</h1>
            <p class="lede">Inspect a URL without opening it. A low score cannot guarantee a safe destination.</p>
        </div>
        <form id="analyzeForm" class="analyzer-card" action="${pageContext.request.contextPath}/analyze" method="post">
            <label for="urlInput">URL to analyze</label>
            <div class="input-row">
                <input id="urlInput" name="url" type="url" maxlength="1000" placeholder="https://example.com/login" required>
                <button type="submit">Analyze</button>
            </div>
            <p class="hint">Scans are stored for review. Remove private tokens and personal details first.</p>
        </form>
    </section>

    <section id="resultPanel" class="result-panel hidden" aria-live="polite">
        <div>
            <p class="eyebrow">Analysis result</p>
            <h2 id="resultStatus">Waiting for scan</h2>
            <p id="resultReason"></p>
        </div>
        <div class="score-box">
            <span id="resultScore">0</span>
            <small>risk score</small>
        </div>
    </section>

    <section class="features">
        <article>
            <h2>URL Heuristics</h2>
            <p>Checks for IP-based hosts, suspicious keywords, long URLs, too many subdomains, and missing HTTPS.</p>
        </article>
        <article>
            <h2>Report Workflow</h2>
            <p>Every scan is saved as pending so an admin can approve or reject reported threats.</p>
        </article>
        <article>
            <h2>Threat Dashboard</h2>
            <p>Review scan history and basic phishing statistics from the MySQL database.</p>
        </article>
    </section>
</main>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
