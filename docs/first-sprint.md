# First sprint checklist

## Discovery
- [ ] Confirm board and state.
- [ ] Confirm streams, years, sections and subject combinations.
- [ ] Confirm attendance rules and who can edit attendance.
- [ ] Confirm guardian linking and parent access rules.
- [ ] Collect approved public college documents for the knowledge base.

## Engineering
- [ ] Run PostgreSQL, Redis and Kafka with Docker Compose.
- [ ] Start Spring Boot and verify `/api/v1/health`.
- [ ] Start FastAPI and verify `/health`.
- [ ] Start React and verify the landing page.
- [ ] Add GitHub Actions build/test workflow.
- [ ] Draw the ER diagram and review it with the college administrator.

## Before real users
- [ ] Implement authentication and resource-level authorization.
- [ ] Remove the temporary cache-eviction endpoint or protect it.
- [ ] Implement the transactional outbox.
- [ ] Add consumer idempotency and DLQ handling.
- [ ] Add security, privacy, backup and restore procedures.
