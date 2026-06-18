# Spring Boot URL Shortener

A small, production-style REST API that turns long URLs into short codes and redirects visitors back to the original address. Built as a clean reference of how I structure Spring Boot services.

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.12-02303A?logo=gradle&logoColor=white)
![Tests](https://img.shields.io/badge/tests-5%20passing-success)

## Features

- Create a short code for any valid URL
- Redirect (`302`) from the short code to the original URL
- Per-link hit counter
- Bean Validation on input, with structured error responses
- Centralised error handling via `@RestControllerAdvice`
- In-memory H2 database, no external setup required

## Tech & design

- **Java 21**, **Spring Boot 3.4**, **Gradle** (with wrapper)
- **Spring Data JPA** + **H2** for persistence
- Layered structure: `web` → `service` → `repository` → `domain`
- DTOs as `record` types; JPA entities never leave the service layer
- Constructor injection throughout; transactions declared on the service

```
web/         REST controllers (request/response only)
service/     business logic, transactions, code generation
repository/  Spring Data JPA repositories
domain/      JPA entities
dto/         request and response records
exception/   domain exceptions + global handler
```

## API

| Method | Path               | Description                         |
|--------|--------------------|-------------------------------------|
| POST   | `/api/v1/urls`     | Create a short URL                  |
| GET    | `/api/v1/urls/{code}` | Fetch metadata for a short URL  |
| GET    | `/{code}`          | Redirect (`302`) to the original URL|

### Example

```bash
# create
curl -X POST http://localhost:8080/api/v1/urls \
  -H "Content-Type: application/json" \
  -d '{"url":"https://www.example.com/a/very/long/path"}'

# -> 201 Created
# {
#   "code": "Ab3xK9p",
#   "shortUrl": "http://localhost:8080/Ab3xK9p",
#   "originalUrl": "https://www.example.com/a/very/long/path",
#   "createdAt": "2026-06-18T20:00:00Z",
#   "hitCount": 0
# }

# follow the short link
curl -i http://localhost:8080/Ab3xK9p   # -> 302 Location: https://www.example.com/...
```

## Run

```bash
./gradlew bootRun
# app on http://localhost:8080  (H2 console at /h2-console)
```

## Test

```bash
./gradlew test
```

Unit tests cover the service logic (mocked repository); an integration test drives the
controller through `MockMvc` against the real application context.

## License

MIT
