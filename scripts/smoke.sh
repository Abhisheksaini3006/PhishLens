#!/usr/bin/env bash
# Run against a local Compose instance. Creates and approves a sample report.
set -euo pipefail
base=http://127.0.0.1:8080
password=$(sed -n 's/^ADMIN_PASSWORD=//p' .env)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
auth=(-u "admin:$password" -b "$tmp/cookies" -c "$tmp/cookies")
curl -fsS --retry 15 --retry-all-errors --retry-delay 2 "$base/" > "$tmp/home"
grep -q analyzeForm "$tmp/home"
for page in admin dashboard; do
    test "$(curl -sS -o /dev/null -w '%{http_code}' "$base/$page.jsp")" = 401
done
test "$(curl -sS -o /dev/null -w '%{http_code}' -d url=invalid "$base/analyze")" = 400
result=$(curl -fsS -d 'url=http://192.0.2.1/update-password' "$base/analyze")
id=$(python3 -c 'import json,sys; r=json.load(sys.stdin); assert r["riskScore"]==56 and r["threatType"]=="PHISHING"; print(r["id"])' <<< "$result")
curl -fsS "${auth[@]}" "$base/admin.jsp" > "$tmp/admin"
csrf=$(sed -n 's/.*name="csrf" value="\([^"]*\)".*/\1/p' "$tmp/admin" | head -1)
test -n "$csrf"
review=(-d "action=approve&id=$id" "$base/admin.jsp")
test "$(curl -sS "${auth[@]}" -o /dev/null -w '%{http_code}' "${review[@]}")" = 403
test "$(curl -sS "${auth[@]}" -o /dev/null -w '%{http_code}' -d "csrf=$csrf" "${review[@]}")" = 302
curl -fsS "${auth[@]}" "$base/dashboard.jsp" > "$tmp/dashboard"
grep -q APPROVED "$tmp/dashboard"
echo "Scan and review checks passed"
