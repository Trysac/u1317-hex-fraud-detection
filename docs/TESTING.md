# Testing

## Running

```sh
mvn test
```

Runs the JUnit 5 and jqwik suites and the `TopologyTestDriver` integration tests. No network, no
live Kafka and no Docker are needed.

## Policy

- Tests exercise the public API and assert every observable effect: returned values, published
  alerts, thrown exceptions (`assertThrows`) and their messages.
- Property tests (`net.jqwik.api.@Property`) state invariants over random input.
- Determinism: the `Clock` is injected, Kafka Streams runs through `TopologyTestDriver`, and no test
  depends on the wall clock or on test order.

## Tiers

A single local tier. Every test runs under `mvn test`; there are no Docker- or service-backed tests
in the repository.

## Layout

Tests live under `src/test/java/io/github/trysac/hex_fraud_detection/`:

- `domain/AmountRuleTest.java` — threshold boundary (`1000.01` flagged, `1000.00` and `999.99` not),
  invalid threshold, null arguments.
- `domain/RuleSettingsTest.java` — accepts a positive limit and window; rejects zero/negative limit and
  zero/negative/null window.
- `domain/PatternRuleTest.java` — test charge then large charge within 10 minutes; 11 minutes later;
  non-small first charge; non-large second charge; test charge after the large charge; other cards;
  invalid settings; null arguments.
- `domain/FraudAlertTest.java` — builds an alert from a violation; rejects blank fields, evidence over
  200 characters and a null instant; `RuleViolation` invariants.
- `domain/RulesPropertiesTest.java` — jqwik properties: `AmountRule` flags exactly the amounts above
  the threshold, `VelocityRule` flags exactly at the limit.
- `application/FraudDetectorTest.java` — one alert per flagging rule, no alert for a clean
  transaction, null arguments; uses a hand-written `CollectingPublisher` fake of `AlertPublisher`.
- `adapters/messaging/CodecsTest.java` — transaction and alert round trips; null, too-long (513),
  wrong field count and malformed number error paths.
- `adapters/messaging/FraudDetectionTopologyTest.java` — with `TopologyTestDriver`: expected topic
  names, one alert per flagged transaction, an event out of order by 30 seconds, amount and pattern
  detection through the topology, and the 100-entry per-card history cap.
- `adapters/console/ConsoleAlertPublisherTest.java` — prints the alert line, rejects null arguments.
- `bootstrap/FraudDetectionFactoryTest.java` — default rules in order, wiring of the use case and the
  topology, null use case.
- `architecture/LayerRulesTest.java` — ArchUnit rules over the main sources: domain free of frameworks
  and JDK-only, application depends only on the domain, core never calls adapters, ports are
  interfaces; test classes are excluded from the analysis.
