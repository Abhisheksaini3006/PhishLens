# PhishLens

Inspect a suspicious URL without opening the destination. PhishLens highlights the parts of a link that triggered its score, saves the result in MySQL and gives a reviewer a queue of pending scans.

**Java 17 · Jakarta Servlet 6 · JSP · Tomcat 10.1 · MySQL 8.4**

## Try it locally

Install Docker with Compose v2 and OpenSSL. From the project root, generate two local passwords once and start the app.

```bash
if [ ! -e .env ]; then
  (umask 077
   echo "DB_PASSWORD=$(openssl rand -hex 24)"
   echo "ADMIN_PASSWORD=$(openssl rand -hex 24)") > .env
fi
docker compose up --build -d
docker compose ps
```

Open [the analyzer](http://127.0.0.1:8080/) after Tomcat starts. Paste this sample link into the form.

```text
http://192.0.2.1/update-password
```

Expect **56/100** from HTTP (+15), an IPv4 host (+25), “update” (+8) and “password” (+8). Open [Admin](http://127.0.0.1:8080/admin.jsp) using the username `admin` and the `ADMIN_PASSWORD` value in your local `.env`. Approve the report and check its new status on the [dashboard](http://127.0.0.1:8080/dashboard.jsp). Review decisions leave the original score unchanged.

Stop with `docker compose down`. Reports persist in the database volume. MySQL reads the initial password and schema when creating that volume. Keep the original credentials when restarting. For startup errors, check `docker compose logs web`.

## How scoring works

| Signal | Points |
| --- | ---: |
| HTTP scheme | 15 |
| IPv4 host | 25 |
| More than four host labels | 15 |
| More than 90 characters | 15 |
| An @ anywhere in the URL | 20 |
| Each distinct keyword matched anywhere, ignoring case | 8 |

Keywords include `login`, `verify`, `secure`, `account`, `update`, `bank`, `password`, `free` and `gift`. The score stops at 100. Scores of 45 or higher produce `PHISHING`. The API label `SAFE` means only that the score fell below 45.

A normal sign-in page can trigger several rules. A malicious page with an ordinary-looking address may score zero. The score is a rule total with no measured probability or accuracy. PhishLens does not resolve domains, inspect pages, follow redirects or query reputation services.

## API

```bash
curl -sS --data-urlencode 'url=https://example.com/about' http://127.0.0.1:8080/analyze
```

Example response for the first scan in an empty database

```json
{
  "id": 1,
  "threatType": "SAFE",
  "riskScore": 0,
  "reason": "No obvious phishing indicators found."
}
```

POST a form field named `url` with an HTTP or HTTPS address of up to 1,000 characters. Invalid input returns 400. Storage failures return 503. Successful submissions create pending reports.

## Development

- Run `mvn verify` with JDK 17 and Maven 3.9 to test the scoring rules and HTML escaping and build `target/phishlens.war`. Unit tests run without MySQL.
- Run `bash scripts/smoke.sh` against the running Compose stack with Python 3 and curl. This creates and approves one test report. GitHub Actions runs both stages on pushes and pull requests.
- For standalone Tomcat 10.1, initialize MySQL using [schema.sql](schema.sql). Set `DB_URL` (JDBC URL), `DB_USER`, `DB_PASSWORD` and `ADMIN_PASSWORD` in the server environment. Deploy the WAR under its chosen context path.
- Start with [URLAnalyzer](src/main/java/com/phishlens/URLAnalyzer.java) for scoring, [AnalyzeServlet](src/main/java/com/phishlens/AnalyzeServlet.java) for requests and [ReviewFilter](src/main/java/com/phishlens/ReviewFilter.java) for access control. Add regression cases in [URLAnalyzerTest](src/test/java/com/phishlens/URLAnalyzerTest.java) when changing rules.

## Privacy and deployment

Use synthetic examples. Full URLs, including query strings and fragments, are stored in the database. Remove tokens and personal information before scanning. Keep `.env` private.

The Compose setup binds to localhost. The scan endpoint accepts anonymous submissions and the reviewer pages use a shared HTTP Basic account. Before exposing the service beyond localhost, configure HTTPS, individual accounts, request limits and a retention policy.


## Synthetic scoring benchmark

Run from the project root with JDK 17 to see how the rules behave on illustrative, manually labeled examples.

```bash
mkdir -p target/benchmark
javac -d target/benchmark src/main/java/com/phishlens/URLAnalyzer.java scripts/Benchmark.java
java -cp target/benchmark Benchmark
```

The counts show true positives, true negatives, false positives and false negatives on these examples only. They cannot establish real-world accuracy. Use an independently labeled dataset for a meaningful evaluation.
