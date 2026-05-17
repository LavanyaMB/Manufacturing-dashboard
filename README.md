# Real-Time Manufacturing Dashboard

A full-stack, event-driven manufacturing monitoring system built with **Spring Boot**, **Vue.js 3**, **Apache Kafka**, and **WebSocket (STOMP)**. Designed to showcase modern Java fullstack architecture patterns.

## Architecture

```
Vue.js SPA  ──REST/JWT──►  Spring Boot  ──Kafka──►  Email Notification
     ▲                          │
     └──────WebSocket───────────┘
              (live data every 2s)
```

- **WebSocket (STOMP)** — pushes live machine sensor data (temperature, pressure, RPM, OEE) to the dashboard every 2 seconds
- **Apache Kafka** — async alert pipeline; when a metric breaches a threshold, a `machine.alert.fired` event is published and consumed by email + WebSocket push consumers
- **JWT + RBAC** — three roles: `ADMIN`, `SUPERVISOR`, `OPERATOR`
- **Redis** — caches last-known metrics per machine for instant dashboard load
- **Flyway** — version-controlled schema migrations

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA |
| Real-time | Spring WebSocket, STOMP, SockJS |
| Messaging | Apache Kafka, Spring Kafka |
| Frontend | Vue.js 3, Vite, Pinia, Vue Router, Chart.js |
| Database | PostgreSQL, Redis |
| Migrations | Flyway |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| DevOps | Docker, Docker Compose, GitHub Actions |

## Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17+
- Node.js 18+

### Run with Docker Compose (recommended)

```bash
git clone https://github.com/yourusername/manufacturing-dashboard.git
cd manufacturing-dashboard
docker-compose up --build
```

| Service | URL |
|---------|-----|
| Vue.js dashboard | http://localhost:5173 |
| Spring Boot API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Kafka UI (Kafdrop) | http://localhost:9000 |

### Default credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@manufacturing.com | Admin@123 |
| Supervisor | supervisor@manufacturing.com | Admin@123 |
| Operator | operator@manufacturing.com | Admin@123 |

### Run locally (development)

**Backend:**
```bash
cd backend
./mvnw spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```

## Project Structure

```
manufacturing-dashboard/
├── backend/                    # Spring Boot application
│   ├── src/main/java/com/manufacturing/
│   │   ├── config/             # Security, Kafka, WebSocket, Redis config
│   │   ├── controller/         # REST controllers
│   │   ├── entity/             # JPA entities
│   │   ├── event/              # Kafka event DTOs
│   │   ├── kafka/              # Producer and consumers
│   │   ├── security/           # JWT filter, util, UserDetailsService
│   │   ├── service/            # Business logic
│   │   ├── simulator/          # @Scheduled machine data generator
│   │   └── websocket/          # STOMP message broadcaster
│   └── src/main/resources/
│       └── db/migration/       # Flyway SQL scripts
├── frontend/                   # Vue.js 3 SPA
│   └── src/
│       ├── api/                # Axios API clients
│       ├── components/         # Reusable components
│       ├── composables/        # useWebSocket, useAuth
│       ├── stores/             # Pinia stores
│       └── views/              # Page components
├── docker/                     # Dockerfiles
├── .github/workflows/          # GitHub Actions CI
└── docker-compose.yml
```

## Key Design Decisions

**Why WebSocket + Kafka (not just one)?**
WebSocket gives low-latency live data (2s updates). Kafka gives durable, retryable alert delivery. If the mail server is down, the alert event stays in Kafka and retries — the monitoring pipeline doesn't break.

**Why Redis?**
On dashboard load, before the first WebSocket message arrives, the UI reads cached metrics from Redis so charts aren't empty. Eliminates the "blank screen on load" UX problem.

**Why Flyway?**
Schema changes are versioned, reproducible, and safe across environments. No `ddl-auto: create-drop` in production.

## API Documentation

Swagger UI available at `http://localhost:8080/swagger-ui.html` after starting the backend.

## License
MIT
