# Back-Fragance — Technical Reference

AI-powered fragrance recommendation API built with Spring Boot 3, Apache Pulsar, PostgreSQL, and OpenRouter LLMs.

---

## Tech Stack

| Layer     | Technology                                                |
|-----------|-----------------------------------------------------------|
| Runtime   | Java 21, Spring Boot 3.4.5                                |
| AI/LLM    | Spring AI 1.0.0-M5 · OpenRouter API (text + vision)       |
| Messaging | Apache Pulsar 3.3.0                                       |
| Database  | PostgreSQL 16 (prod) · H2 file-based (dev)                |
| API Docs  | Springdoc OpenAPI 2.3.0 · API-first code generation       |
| Security  | API Key (X-API-Key) · Bucket4j rate limiting (20 req/min) |
| Testing   | Karate · Gatling · Pitest (mutation)                      |
| Build     | Maven 3 · Docker multi-stage (Eclipse Temurin 21 Alpine)  |

---

## Architecture

Hexagonal architecture with ports & adapters, organized by domain module:

```
com.ejemplo.backfragance/
├── catalog/               # Core recommendation logic
│   ├── api/               # REST controllers
│   ├── application/       # FraganceAgent (matching + LLM)
│   ├── ports/             # LlmClient, PerfumeRepository (interfaces)
│   └── infrastructure/    # ChatModelAdapter, JsonPerfumeRepository
├── actitud/               # Attitude/personality classification
├── look/                  # Visual style analysis (vision LLM)
├── plan/                  # Occasion classification
├── messaging/             # Pulsar event publishing + JPA persistence
│   ├── domain/            # RecommendationResultEvent (record)
│   ├── ports/             # EventPublisher (interface)
│   └── infrastructure/    # PulsarEventPublisherAdapter, RecommendationRecord (JPA)
└── infrastructure/
    └── security/          # ApiKeyInterceptor, RateLimitFilter, SecurityConfig
```

---

## Recommendation Flow

```
Client GET /generateFraganceAdult?genero=mujer&actitud=sofisticacion&plan=cita&look=elegante
  │
  ├─ ApiKeyInterceptor  →  validate X-API-Key header
  ├─ RateLimitFilter    →  check 20 req/min bucket per IP
  │
  └─ RecommendationEventService
        └─ FraganceAgent.recommendPerfumes()
              1. Load perfume catalog (JsonPerfumeRepository)
              2. Filter by gender category
              3. Build ideal vector from attitude/plan/look matrices (season-aware)
              4. Compute Euclidean distance for each perfume across 5 dimensions
              5. Select top-15 candidates
              6. LLM prompt → select 6 final perfumes (JSON output)
              7. Enrich with scores
        └─ Publish RecommendationResultEvent to Pulsar async
              └─ Consumer persists to recommendation_records (PostgreSQL)

HTTP 200 → List<Perfume> (6 items)
```

**5 matching dimensions:**
- Chords (Amaderado / Cítrico / Dulce for men · Frutal / Floral / Dulce for women)
- DayTime (Día / Noche)
- Season (auto-detected from current date)
- Projection (Íntima → Enorme)
- Longevity (Escasa → Muy Duradera)

---

## API Endpoints

All endpoints require header `X-API-Key: <key>`.

| Method | Path                     | Description                                | Key Params                                |
|--------|--------------------------|--------------------------------------------|-------------------------------------------|
| GET    | `/generateFraganceAdult` | Adult perfume recommendations              | `genero`, `actitud`, `plan`, `look`       |
| GET    | `/generateFraganceKids`  | Kids perfume recommendations               | `genero`, `color`, `superheroe`, `animal` |
| GET    | `/generateActitud`       | Classify user attitude from text           | `descripcion`                             |
| GET    | `/generatePlan`          | Classify occasion from text                | `descripcion`                             |
| POST   | `/generateLook`          | Classify style from uploaded image (≤5 MB) | `foto` (multipart)                        |

Interactive docs: `http://localhost:8080/swagger-ui.html`

**Attitude values:** `Seguridad` · `Relajación` · `Sofisticación` · `Atrevimiento` · `Coquetería` · `Energía`

**Plan values:** `Trabajo` · `Cita Romántica` · `En Casita` · `Gym` · `Fiesta`

**Look values:** `Casual` · `Elegante` · `Deportivo` · `Urban` · `Hippie`

---

## Environment Variables

| Variable               | Description                         | Default                                   |
|------------------------|-------------------------------------|-------------------------------------------|
| `OPENROUTER_API_KEY`   | OpenRouter authentication key       | —                                         |
| `OPENROUTER_BASE_URL`  | LLM API base URL                    | `https://openrouter.ai/api`               |
| `OPENROUTER_MODEL`     | Model ID                            | `openrouter/free`                         |
| `PULSAR_SERVICE_URL`   | Pulsar broker URL                   | `pulsar://localhost:6650`                 |
| `DATABASE_URL`         | JDBC connection string              | `jdbc:h2:file:./data/fragrance-analytics` |
| `DATABASE_USERNAME`    | DB username                         | `sa`                                      |
| `DATABASE_PASSWORD`    | DB password                         | _(empty)_                                 |
| `API_KEY`              | Static key for X-API-Key validation | —                                         |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed origins     | —                                         |
| `SERVER_PORT`          | HTTP port                           | `8080`                                    |

---

## Running Locally

### With Docker Compose (recommended)

```bash
# Set required secrets
export OPENROUTER_API_KEY=<your-key>
export API_KEY=<your-api-key>
export CORS_ALLOWED_ORIGINS=http://localhost:5173

docker compose up --build
```

Services started:
- `app` → http://localhost:8080
- `pulsar` → broker: 6650 · admin: http://localhost:8081
- `postgres` → localhost:5432 / db: `fragrance_analytics`

### Without Docker (dev mode)

```bash
mvn spring-boot:run
```

Uses H2 file database (`./data/fragrance-analytics`) and expects Pulsar at `pulsar://localhost:6650`.

H2 console available at `http://localhost:8080/h2-console`.

---

## Running Tests

```bash
# Unit + integration tests
mvn test

# Performance tests (Gatling)
mvn gatling:test

# Mutation tests (Pitest)
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

---

## Data

Perfume catalog is loaded from `data/perfumes_zara.json` at startup.

Four categories: `PerfumeMan` · `PerfumeWoman` · `PerfumeBoys` · `PerfumeGirls`

The catalog is kept in memory and reloaded on each application start.

---

## Infrastructure

**Docker multi-stage build:**
1. Stage `builder` — Eclipse Temurin JDK 21 Alpine + Maven package
2. Stage `runtime` — Eclipse Temurin JRE 21 Alpine + app JAR

**Pulsar topic:** `fragrance-recommendation-results`

**PostgreSQL table:** `recommendation_records` (JPA-managed, `ddl-auto=update`)

**Deployment target:** Railway.app · CI/CD: GitLab CI (`.gitlab-ci.yml`)
