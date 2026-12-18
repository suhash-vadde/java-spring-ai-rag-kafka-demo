# Legacy API Reverse-Engineering & RAG Assistant

**Understand a legacy API you own — from its OpenAPI spec, sample JSON, and logs — then generate a migration report and ask questions about it.**

Built by **Suhash Vadde**, Senior Java Developer (Java 21, Spring Boot, Kafka, cloud, AI/LLM integration).
Portfolio project: production work at AT&T / Lowe's is proprietary, so this repo demonstrates the same engineering judgement in the open. No production users, scale, or metrics are claimed.

> ⚖️ **Ethical use only.** Analyze systems you own or have written permission to analyze. This tool does **not** bypass authentication, authorization, DRM, rate limits, or access controls, and must not be used to probe third-party systems without permission.

![Architecture](docs/architecture.svg)

## Why this exists
Migration teams inherit undocumented services. Specs drift, logs are the only truth, and knowledge lives in people's heads. This assistant:
1. **Ingests** an OpenAPI document, sample JSON payloads, or access logs.
2. **Infers** endpoints, methods, status codes, and payload schemas.
3. **Generates** a Markdown migration report: inventory, risks, deprecation candidates, suggested Spring Boot target design.
4. **Answers questions** over the ingested material with a pluggable RAG layer (stub by default, Spring AI / pgvector ready).
5. **Streams** document events through Kafka with an idempotent consumer, so analysis can run as a pipeline.

## Quickstart
```bash
# Tests only — no Kafka, no API keys needed
mvn test

# Run the API
mvn spring-boot:run
# -> http://localhost:8080

# Or full stack (app + Kafka + Postgres/pgvector)
docker compose up --build
```

## API examples
```bash
# 1) Analyze an OpenAPI spec (JSON)
curl -s -X POST localhost:8080/api/analyze/openapi \
  -H 'Content-Type: application/json' \
  -d '{"openapi":"3.0.0","info":{"title":"Billing","version":"1"},"paths":{"/invoices":{"get":{"responses":{"200":{}}}}}}'

# 2) Infer endpoints from access logs
curl -s -X POST localhost:8080/api/analyze/logs \
  -H 'Content-Type: text/plain' \
  --data-binary $'GET /invoices/42 200 12ms\nPOST /invoices 201 40ms\nGET /invoices/42 404 3ms'

# 3) Migration report (Markdown) for the last analysis
curl -s localhost:8080/api/report

# 4) RAG Q&A over ingested documents
curl -s -X POST localhost:8080/api/demo/documents -H 'Content-Type: application/json' \
  -d '{"eventId":"e1","docId":"d1","text":"Invoices are created via POST /invoices with OAuth2 JWT"}'
curl -s 'localhost:8080/api/demo/ask?q=How are invoices created?'
```
Sample inputs live in [`samples/`](samples/).

## Architecture
```mermaid
flowchart LR
  Client -->|OAuth2 JWT| API[Spring Boot REST API]
  API --> Analyzer[Analyzer Service]
  Analyzer --> Report[Migration Report Generator]
  API --> RAG[RAG Service - stub / Spring AI]
  RAG --> VS[(Vector store - in-memory / pgvector)]
  Kafka[(Kafka: document-events)] --> Consumer[Idempotent Consumer]
  Consumer --> RAG
  Analyzer --> Store[(Analysis Store)]
  Report --> Store
```

| Module | Responsibility |
|---|---|
| `analyzer/` | Parse OpenAPI, infer schemas from JSON, mine endpoints from logs |
| `report/` | Turn an analysis into a Markdown migration report |
| `rag/` | Ingest + Q&A, idempotent by event id, pluggable LLM/vector store |
| `kafka/` | Idempotent document-event consumer |
| `api/` | REST controllers: `/api/analyze/*`, `/api/report`, `/api/demo/*` |
| `config/` | OAuth2 resource-server security |

## Tech stack
Java 21 · Spring Boot 3.4 · Spring Security OAuth2/JWT · Apache Kafka · JUnit 5 / Mockito · Maven · Docker Compose · GitHub Actions CI

## Roadmap
- [ ] Spring AI ChatClient + pgvector profile (`--spring.profiles.active=ai`)
- [ ] OpenAPI YAML + `$ref` resolution, schema diff between versions
- [ ] PII redaction before LLM calls, prompt guardrails, RAG evaluation harness
- [ ] Testcontainers (Kafka/Postgres), OpenTelemetry tracing, dead-letter topic
- [ ] HTML report export, endpoint deprecation scoring

## Contributing
See [CONTRIBUTING.md](CONTRIBUTING.md). Issues and PRs welcome — especially sample legacy specs/logs (sanitized, permission-cleared only).

## License
MIT — see [LICENSE](LICENSE).
