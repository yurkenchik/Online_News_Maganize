# Online News Magazine

A web application that works like a modern online newspaper. Java 21, Spring Boot, PostgreSQL, plain HTML and JavaScript pages over a REST API.

**Built so far:** Accounts, which covers signing up and in, staff accounts and roles, blocking, and deleting an account.

## Run it

You need Docker (running) and a JDK from 21 to 23. The build also needs an installed JDK 21.

```bash
./start.sh
```

Then open <http://localhost:8080>. The script starts the database, creates the System Administrator and starts the magazine. The first run writes random settings to `.env`, which stays on your computer; the System Administrator's email and password are in it (`SEED_EMAIL`, `SEED_PASSWORD`). If port 8080 or 54329 is taken, change it in `.env`.

Stop the magazine with Ctrl+C and the database with `docker compose down` (add `-v` to erase the data).

## Test it

```bash
./gradlew test
```

The tests start their own throwaway database in Docker. Gradle runs on JDK 21 to 23, so point `JAVA_HOME` at one of them.

## Find your way

| Where | What |
|---|---|
| `src/main/java/com/onlinenewsmagazine/<module>/` | one folder per module, each with `domain`, `application`, `infrastructure`, `presentation` |
| `src/main/resources/static/` | the web pages |
| `src/main/resources/db/migration/` | the database tables |
| [`docs/news-magazine/`](docs/news-magazine/README.md) | the whole system: requirements, design, architecture, decisions |
| [`docs/accounts/`](docs/accounts/README.md) | the Accounts module |
