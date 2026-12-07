# Architecture notes

## Ownership boundaries

- Spring Boot owns users, roles, admissions, student records, academic rules and audit.
- PostgreSQL is authoritative.
- Kafka distributes durable domain events to independent consumers.
- Redis accelerates selected reads and stores short-lived state.
- FastAPI/LangGraph orchestrates AI; it calls authorized backend APIs for protected records.
- React is a presentation client and is never a security boundary.

## Event reliability

The sample producer is a teaching example only. For critical events:
1. Commit the business row and an `event_outbox` row in one PostgreSQL transaction.
2. Publish pending outbox rows to Kafka.
3. Mark rows published after broker acknowledgement.
4. Consumers deduplicate by event ID.
5. Retry transient failures and send exhausted messages to a DLQ.

## Cache safety

- Use cache-aside for public, low-sensitivity data first.
- Define TTL and invalidation for each cache.
- Do not cache student/parent records in shared keys.
- Redis outage should not make PostgreSQL data inaccessible.

## AI safety

- No direct AI database access.
- No arbitrary student ID lookup from model-generated arguments.
- Resolve identity server-side and authorize every tool call.
- Require user confirmation for write operations.
- Ground public college answers in approved source documents.
