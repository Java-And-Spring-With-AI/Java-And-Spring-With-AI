---
sessionId: session-261116-101226-o2mf
---

# Requirements

- **Goal:** Add a read-only refund-status tool to the existing `POST /api/support/requests/analyze` flow, backed by the existing `support_rag` PostgreSQL datasource, without changing `SupportAnalysis`.
- **In scope:** Boot-managed Flyway/JPA setup, refunds migration and seed data, entity/repository, one Spring AI tool, prompt/advisor integration, focused tests, and conditional live verification.
- **Out of scope:** Refund writes, a new REST endpoint, replacing RAG/pgvector initialization, or broad persistence/tool abstractions.
- **Done when:** Fresh databases migrate to V1; legacy non-empty RAG schemas can be baselined once at version 0 so V1 runs; normal startup keeps automatic baselining disabled.
- **Done when:** `RefundTools` returns seeded status values, `INVALID_ID`, or `NOT_FOUND` according to the lookup contract.
- **Done when:** Specific-ID questions invoke the tool, missing-ID questions request the ID, and general policy questions continue to use RAG, while summary and response JSON contracts remain intact.
- **Done when:** Maven tests pass; isolated fresh-database and guarded legacy-database checks prove migration sequencing and vector preservation; available Ollama endpoint checks record whether a refunds query actually occurred.

# Technical Design

- **Decision — startup:** Rely on Boot's database-initialization dependency detection, not custom bean dependencies. `SpringJdbcDependsOnDatabaseInitializationDetector` makes the auto-configured `JdbcTemplate` depend on Flyway; `PgVectorStoreAutoConfiguration` consumes that template, so Flyway completes before `PgVectorStore.afterPropertiesSet`, while JPA validation is ordered after Flyway as well. This order is mandatory: pgvector creating `vector_store` first would make a fresh schema non-empty and Flyway would reject it with automatic baselining disabled.
- **Decision — advisor chain:** Give the safeguard and structured validator explicit orders such as `HIGHEST_PRECEDENCE + 100` and `+ 200`, respectively, ahead of Spring AI 2.0.1's auto-registered `ToolCallingAdvisor` at `+ 300`. Smaller values execute first/outermost, so safety sees the original request and validation sees only final JSON. Do not use `HIGHEST_PRECEDENCE` itself: `StructuredOutputValidationAdvisor` requires a value strictly inside the precedence bounds.
- **Decision — verification:** Keep automated coverage lightweight with repository-mocked tool tests and a stub-model advisor-chain test; do not add Testcontainers solely for this introductory example. Use Docker PostgreSQL startup/SQL checks and, when Ollama is available, SQL logging to prove live tool execution.
- Add managed dependencies in `pom.xml`: `spring-boot-starter-data-jpa`, Boot 4's `spring-boot-starter-flyway`, and `flyway-database-postgresql`; retain the current runtime PostgreSQL driver.
- Configure `src/main/resources/application.properties` with Hibernate schema validation and explicit disabled Flyway auto-baselining. Continue using the auto-configured datasource, `JdbcTemplate`, and pgvector schema initialization; do not migrate, clean, drop, or recreate `vector_store`. Avoid a hand-built `JdbcTemplate`, manually built `PgVectorStore`, or second datasource because these can bypass Boot's Flyway dependency ordering.
- `src/main/resources/db/migration/V1__create_refunds.sql` owns both the exact `refunds(refund_id VARCHAR(7) PRIMARY KEY, status VARCHAR(20) NOT NULL)` DDL and the two required seed rows.
- Add `Refund`/`RefundStatus` under the existing domain area, a `RefundRepository` in a repository package, and `RefundTools` in a tool package. There is no existing JPA/tool analog in this module; follow the module's constructor-injection/component style in `SupportRequestProxy` and `SupportRequestService`.
- Wire `RefundTools` into `SupportRequestProxy` and attach it request-locally with `.tools(refundTools)`, preserving the controller/service path, RAG lookup, converter, evaluators, and `SupportAnalysis` shape.
- **Contract:** `getRefundStatus(String refundId)` accepts only the full, case-sensitive form `RF-` plus four digits; null, blank, padded, lowercase, or otherwise malformed values return `INVALID_ID` without querying. Valid absent IDs return `NOT_FOUND`; present IDs return the enum name such as `PROCESSING` or `COMPLETED`.
- Prompt rules must isolate tool-derived facts to `suggestedResponse`; `summary` reflects only the customer text. Ask for a missing ID, use the tool for a supplied specific ID, and retain knowledge excerpts for general policy/timing questions. Since `SafeGuardAdvisor` scans all prompt contents, including the default system text, new wording must not contain any exact entry from `INJECTION_PATTERNS` (notably `system prompt`) or every request will short-circuit.
- The one-time legacy startup command is `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.flyway.baseline-on-migrate=true --spring.flyway.baseline-version=0"`; after it creates history and applies V1, subsequent starts omit both overrides.

# Testing

- Tool tests: seeded/found repository result returns its enum string; well-formed absent ID returns `NOT_FOUND`.
- Tool tests: malformed and null IDs return `INVALID_ID` and never call the repository.
- Fresh PostgreSQL: create and use a separate `support_rag_fresh` scratch database; startup proves Flyway runs before pgvector creation, creates V1/refunds and `vector_store`, and passes Hibernate validation. Never empty, clean, recreate, or drop `support_rag` for this scenario.
- Existing non-empty `support_rag` without Flyway history: record `vector_store` row count, expect the first normal startup to fail safely, run the one-time version-0 baseline startup, verify baseline V0 plus V1 and two refund rows with the vector count unchanged, then verify a normal restart succeeds without a new history row.
- Endpoint: `RF-1042` and `RF-9999` each cause a `refunds` select and produce processing/not-found guidance respectively; summaries do not claim database facts absent from the message.
- Endpoint: missing-ID and general refund-timing requests cause no `refunds` select; the former asks for the ID and the latter uses the refund-policy excerpt (5 business days).
- Advisor regression with a stub `ChatModel`: an injection request returns safeguard JSON with zero model/repository calls; a tool-call response followed by valid JSON performs exactly one repository call and two model calls, proving validation does not retry the intermediate tool turn.

# Assumptions & Open Questions

- **Assumption:** Do not add containerized database test infrastructure, to keep the first tool example small and because the project currently has no tests or Testcontainers dependency. Alternative: add PostgreSQL Testcontainers coverage for Flyway/JPA; impact: without local PostgreSQL, Maven tests prove tool logic/compilation but not migration startup, so the final report must state that gap plainly.

# Delivery Steps

### ✓ Step 1: Establish Refund Persistence
Goal: Make Flyway the owner of the refunds schema and expose validated, read-only JPA access through Boot-managed initialization.
Scope: `pom.xml`, `src/main/resources/application.properties`, `src/main/resources/db/migration/V1__create_refunds.sql`, refund domain types, and `RefundRepository`.
Acceptance Criteria:
- [ ] Boot 4 Flyway, PostgreSQL Flyway, and Spring Data JPA dependencies use project-managed versions, and both Flyway and JPA reuse the configured `support_rag` datasource.
- [ ] V1 creates the exact requested columns/constraints and seeds `RF-1042=PROCESSING` and `RF-1043=COMPLETED`; it contains no operation against `vector_store`.
- [ ] Hibernate validates, rather than creates/updates, the assigned string-ID entity and string-mapped enum after Flyway runs.
- [ ] Automatic baseline-on-migrate remains false; the documented one-time version-0 override allows V1 to run on a legacy non-empty schema and is not required thereafter.
- [ ] The implementation retains Boot's auto-configured datasource/`JdbcTemplate` path so Flyway is guaranteed before pgvector table initialization and JPA validation.
Verification: `.\mvnw.cmd test` → green

### ✓ Step 2: Prove Safe Database Startup
Goal: Demonstrate fresh and legacy migration paths without risking the existing RAG database or vectors.
Scope: Conditional runtime verification against Docker container `pgvector-db`; no production files beyond Step 1.
Acceptance Criteria:
- [ ] Create/use only a separate `support_rag_fresh` scratch database for the fresh path; one-off datasource override startup succeeds and SQL confirms V1, two seeded refunds, and pgvector's table, proving Flyway initialized first.
- [ ] Never clean, empty, recreate, or drop `support_rag`; before touching its migration state, record `SELECT count(*) FROM vector_store` through `docker exec pgvector-db psql -U postgres -d support_rag`.
- [ ] If `support_rag` is non-empty and has no Flyway history, plain startup fails with the expected non-empty-schema error; immediately use the documented one-time baseline-at-0 command rather than changing defaults.
- [ ] After baselining, `SELECT installed_rank, version, type, success FROM flyway_schema_history ORDER BY installed_rank` shows a version 0 baseline and successful V1, `refunds` has exactly two rows, and the vector count is unchanged; record the history-row count, then verify a normal no-web restart succeeds without increasing it.
- [ ] If the legacy database was already baselined, do not force or recreate that state; verify its history/refunds/vector invariants and report the skipped expected-failure branch.
Verification: `docker exec pgvector-db psql ...` pre/post queries plus `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.main.web-application-type=none ..."` for the isolated fresh, expected-failure, baseline-at-0, and normal-restart sequence → all recorded assertions hold

### ✓ Step 3: Integrate and Verify the Tool Loop
Goal: Resolve specific refund IDs through Spring AI's built-in tool loop while preserving safeguards, final JSON validation, RAG policy behavior, and the endpoint contract.
Scope: `RefundTools`, `SupportRequestProxy`, focused tests under `src/test/java`, and conditional runtime verification through `/api/support/requests/analyze`.
Acceptance Criteria:
- [ ] The single annotated tool has a reader-friendly description/example, delegates valid IDs to `RefundRepository.findById`, and implements the exact status/error contract with unit coverage including no lookup for invalid input.
- [ ] `SupportRequestProxy` receives `RefundTools`, registers it via request `.tools(refundTools)`, and uses strictly valid orders with safeguard < validation < auto-registered tool advisor (for example `HIGHEST_PRECEDENCE + 100`, `+ 200`, `+ 300`).
- [ ] A focused `SupportRequestProxy`/equivalent `ChatClient.builder(stub)` test proves injection yields safeguard JSON with no model or repository call, while one tool-call turn followed by valid JSON yields exactly one repository call and two model calls.
- [ ] Prompt instructions keep summaries customer-only, permit tool results only in `suggestedResponse`, request a missing ID, and reserve RAG excerpts for general policy guidance; the resulting system text contains none of the configured injection-pattern phrases.
- [ ] Existing endpoint, `SupportAnalysis`, conversion, bean validation, relevance evaluation, and summary fact-checking remain unchanged and passing.
- [ ] If PostgreSQL and Ollama are available, all four requested endpoint scenarios are exercised; SQL logs show refund selects only for the two supplied-ID cases, proving actual tool execution/non-execution.
- [ ] The implementation handoff lists changed files, the one-time baseline command, automated results, live results, and any unavailable-service gaps.
Verification: `.\mvnw.cmd test` → green