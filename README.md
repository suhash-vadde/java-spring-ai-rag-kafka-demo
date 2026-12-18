# Java Spring AI RAG + Kafka Demo
Demo project by Suhash Vadde. Clearly a portfolio demo: no production users, scale, or metrics are claimed. Production Java/AI work at AT&T and Lowe's is proprietary; this repo shows structure and judgement in the open.

## Architecture
```mermaid
flowchart LR
  Client -->|OAuth2 JWT| API[Spring Boot REST API]
  API --> RAG[RAG Service]
  RAG --> VS[(In-memory vector store demo)]
  RAG --> LLM[Chat/embedding client - pluggable, stub by default]
  Kafka[(Kafka topic: document-events)] --> Consumer[Idempotent Kafka consumer]
  Consumer --> RAG
```
## Run
Requires Java 21 + Maven. `mvn test` runs unit tests without Kafka or API keys (stubs). `mvn spring-boot:run` starts API on :8080; set `SPRING_KAFKA_BOOTSTRAP_SERVERS` and OAuth2 issuer env vars for real integrations. Default profile uses stub LLM/vector store so reviewers can run it safely.
## What I would add in production
Real embedding model + pgvector, chunking/evaluation harness, prompt guardrails + PII redaction, Testcontainers, OpenTelemetry tracing, rate limiting, dead-letter topic, schema registry, CI/CD.
