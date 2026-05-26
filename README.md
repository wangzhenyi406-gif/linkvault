# LinkVault

A URL shortener service with real-time click analytics, built with Spring Boot 3 and MySQL.

## Features

- **Short Link Creation** — Generate 6-character short codes or use custom aliases
- **Click Tracking** — Record every click with IP, User-Agent, and Referrer
- **Analytics Dashboard** — Daily click trends, top referrers, browser breakdown
- **Redis Caching** — Sub-millisecond link lookups with 24h TTL cache
- **Async Recording** — Click events are recorded asynchronously to avoid redirect latency

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.4, Java 17 |
| Database | MySQL 8, MyBatis-Plus |
| Cache | Redis 7 |
| API Docs | Knife4j (Swagger UI) |
| Container | Docker, Docker Compose |

## Architecture

```
Client → GET /{shortCode} → LinkController
                                ↓
                          LinkService (Redis cache check)
                                ↓ (cache miss)
                          MySQL query + Redis cache write
                                ↓
                          302 Redirect
                                ↓ (async)
                          ClickRecorder → click_events + daily_stats
```

## Quick Start

```bash
# One command to start everything
docker-compose up -d

# Access
# API:      http://localhost:8080/api/links
# Swagger:  http://localhost:8080/doc.html
# Redirect: http://localhost:8080/{shortCode}
```

### Local Development

```bash
# Start MySQL and Redis
docker-compose up -d mysql redis

# Run the app
mvn spring-boot:run
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/links` | Create short link |
| GET | `/api/links` | List links (paginated) |
| PUT | `/api/links/{id}/toggle` | Enable/disable link |
| DELETE | `/api/links/{id}` | Delete link |
| GET | `/api/links/{id}/stats` | Get click analytics |
| GET | `/api/links/check/{shortCode}` | Check alias availability |
| GET | `/{shortCode}` | Redirect to original URL |

## Testing

```bash
mvn test
```

## Design Decisions

- **Redis for hot path**: Link lookups go through Redis first to keep redirect latency under 5ms
- **Async click recording**: Click events are written asynchronously so redirects aren't blocked by DB writes
- **Daily stats aggregation**: Pre-aggregated daily counts avoid expensive COUNT queries on the click_events table
- **MyBatis-Plus**: Reduces boilerplate while keeping SQL control for complex queries
