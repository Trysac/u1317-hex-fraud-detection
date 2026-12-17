# Single Maven module with package-per-layer hexagonal architecture

Status: accepted (generated, pending human review)

## Context

The build file is fixed to exactly one Maven module, yet the rules must be testable and reusable without Kafka, and the repository mandates a hexagonal layout with inward-pointing dependencies.

## Decision

Represent the four layers as top-level packages under io.github.trysac.hex_fraud_detection: domain (pure JDK, records and a sealed event interface), application (FraudDetector use case plus inbound/outbound port interfaces), adapters (Kafka Streams messaging adapter, console publisher) and bootstrap (factory wiring). Kafka Streams is imported only by adapters.messaging and bootstrap; ArchUnit tests in src/test enforce the layer rules.

## Consequences

Rules run in plain JUnit without Kafka; adding a transport or persistence only adds an adapter; the layering is mechanically enforced in every CI run; the Kafka topology keeps a bounded per-card history store so late events inside the grace window are still detected.
