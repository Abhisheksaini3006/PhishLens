document.addEventListener("DOMContentLoaded", function () {
    var form = document.getElementById("analyzeForm");
    if (!form) {
        return;
    }

    form.addEventListener("submit", function (event) {
        event.preventDefault();

        var button = form.querySelector("button");
        var originalText = button.textContent;
        var formData = new URLSearchParams();
        formData.append("url", document.getElementById("urlInput").value);

        button.disabled = true;
        button.textContent = "Scanning...";

        fetch(form.action, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        })
            .then(function (response) {
                if (!response.ok) {
                    return response.json().then(function (body) {
                        throw new Error(body.message);
                    });
                }
                return response.json();
            })
            .then(function (response) {
                document.getElementById("resultPanel").classList.remove("hidden");
                document.getElementById("resultStatus").textContent =
                    response.threatType === "PHISHING" ? "Potential phishing URL" : "Below the risk threshold";
                document.getElementById("resultReason").textContent = response.reason;
                document.getElementById("resultScore").textContent = response.riskScore;
            })
            .catch(function (error) {
                document.getElementById("resultPanel").classList.remove("hidden");
                document.getElementById("resultStatus").textContent = "Scan failed";
                document.getElementById("resultReason").textContent = error.message;
                document.getElementById("resultScore").textContent = "-";
            })
            .finally(function () {
                button.disabled = false;
                button.textContent = originalText;
            });
    });
});
