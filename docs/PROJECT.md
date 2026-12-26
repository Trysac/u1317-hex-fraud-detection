# Project record

## Objective

Fraud detection with a pure-domain rule engine (velocity, amounts, patterns) and a Kafka Streams
adapter, hexagonal and DDD.

## Scope

In scope:

- Pure-domain rules `VelocityRule`, `AmountRule` and `PatternRule`, the value objects `RuleSettings`,
  `AmountThreshold`, `Transaction` and `RuleViolation`, and the sealed `DomainEvent` interface with its
  only permitted record `FraudAlert`.
- The `FraudDetector` use case and the ports `EvaluateTransactionUseCase` and `AlertPublisher`.
- The Kafka Streams topology (`transactions` -> `fraud-alerts`) with a bounded per-card history store,
  and the console alert publisher.
- Bootstrap defaults and wiring in `FraudDetectionFactory`.
- ArchUnit layer rules, jqwik property tests and `TopologyTestDriver` integration tests.

Out of scope, from the specification:

- Machine-learning scoring.
- Case management.
- A UI.
- Real card data.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 2328700 / 150761 |
| Hours (human) | pending measurement |
| Cost (USD) | 1.3228 |

## Factory run u1317 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-17 | generation | glm-5.3 | yes | 6290 | 41427 | 0 | 0 | 0.1911 |
| 2026-12-17 | generation | glm-5.3 | yes | 6298 | 39474 | 0 | 0 | 0.1825 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 98018 | 6872 | 0 | 375744 | 0.2652 |
| 2026-12-17 | fix-2 | glm-5.3 | no | 106036 | 14210 | 0 | 186752 | 0.2595 |
| 2026-12-17 | fix-3 | glm-5.3 | no | 77644 | 4372 | 0 | 208896 | 0.1822 |
| 2026-12-17 | fix-4 | glm-5.3 | no | 43692 | 1707 | 0 | 45952 | 0.0806 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 18251 | 279 | 0 | 35968 | 0.0361 |
| 2026-12-17 | audit | deepseek-v4.1-flash-1017 | no | 208689 | 30977 | 0 | 888064 | 0.1051 |
| 2026-12-17 | docs | deepseek-v4.1-flash-1017 | no | 22406 | 11443 | 0 | 0 | 0.0205 |

Total: $1.3228. Prices: huawei line, as measured by its adapter. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).

### Run summary

| Field | Value |
|---|---|
| Configuration | config-2 |
| Generation model | glm-5.3 |
| Generation effort | low |
| Fix rounds | 1 |
| Elapsed (queue to ready) | 858.2 min |

| Round | Gate results |
|---|---|
| 0 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 1 | format ok, lint ok, semgrep ok, tests failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 2 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 3 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 4 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 5 | run by hand on 2026-12-26, on Linux: every gate ok |
