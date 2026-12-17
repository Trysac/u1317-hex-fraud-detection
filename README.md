# hex-fraud-detection

Fraud detection with a pure-domain rule engine (velocity, amounts, patterns) and a Kafka Streams
adapter — hexagonal architecture and DDD in the single Maven module
`io.github.trysac:hex-fraud-detection`, package `io.github.trysac.hex_fraud_detection`, Java 21.

## Why

Fraud rules often live inside stream-processing code, so they cannot be tested or reused without
Kafka. Here the rules are a pure domain and Kafka Streams is only an adapter.

## Installation

Java 21 is required. Maven coordinates: `io.github.trysac:hex-fraud-detection`. The runtime
dependency is `org.apache.kafka:kafka-streams`; tests use `org.apache.kafka:kafka-streams-test-utils`
and `com.tngtech.archunit:archunit-junit5`. Until the artifact is published, build and install it
from source with `mvn install`.

## Usage

```java
import io.github.trysac.hex_fraud_detection.bootstrap.FraudDetectionFactory;
import io.github.trysac.hex_fraud_detection.domain.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

var detector = FraudDetectionFactory.fraudDetector(alert -> {}, Clock.systemUTC());
var violation = new AmountRule(new AmountThreshold(new BigDecimal("1000.00")))
    .evaluate(new Transaction("tx-1", "card-1", new BigDecimal("1000.01"), Instant.now()), List.of());
var topology = FraudDetectionFactory.topology(detector); // transactions -> fraud-alerts
```

## Rules

- `VelocityRule` — `new VelocityRule(new RuleSettings(5, Duration.ofSeconds(60)))` flags the 6th
  transaction of one card inside a 60-second window and not the 6th one 61 seconds later. The window
  is order-insensitive: a prior transaction counts when it is within the window in either direction,
  so a late event inside the grace window is still detected.
- `AmountRule` — `new AmountRule(new AmountThreshold(new BigDecimal("1000.00")))` flags `1000.01`
  and not `1000.00`.
- `PatternRule` — `new PatternRule(new BigDecimal("1.00"), new BigDecimal("500.00"),
  Duration.ofMinutes(10))` flags a test charge under `1.00` followed by a charge over `500.00`
  within 10 minutes.

Every `FraudAlert` domain event carries the rule id and the evidence. Rule settings are value
objects that reject a non-positive limit with `IllegalArgumentException`.

## Public API

- `FraudDetector` (implements `EvaluateTransactionUseCase`) — `evaluate(Transaction, List<Transaction>)`
  returns one `FraudAlert` per flagging rule, in rule order, and publishes each through `AlertPublisher`.
- `FraudRule`, `VelocityRule`, `AmountRule`, `PatternRule` — each returns `Optional<RuleViolation>`.
- `Transaction`, `RuleViolation`, `FraudAlert`, `RuleSettings`, `AmountThreshold` — immutable records
  that validate in their compact constructor.
- `FraudDetectionFactory` — `defaultRules()`, `fraudDetector(AlertPublisher, Clock)`,
  `topology(FraudDetector)`.
- `Codecs` (`adapters.messaging`) — `encodeTransaction`/`decodeTransaction`,
  `encodeAlert`/`decodeAlert` for the pipe-separated wire format.
- `Text.normalize` — trims and lower-cases, throwing `BlankInputException` on blank input.

Errors: constructors and codecs throw `IllegalArgumentException` (or `NullPointerException` for null
arguments) with a fixed message, for example `transactionId must not be blank`, `amount must be
positive`, `expected 4 fields, got 3`, `encoded record exceeds 512 characters`. `BlankInputException`
extends `IllegalArgumentException`.

Limits: identifiers at most 64 characters; evidence and violations at most 200 characters; encoded
topic records at most 512 characters; per-card Kafka history at most 100 entries with 10-minute
retention in an in-memory store.

Options: each rule takes its settings through its constructor; `FraudDetectionFactory.defaultRules()`
returns velocity 5/60 s, amount 1000.00 and pattern 1.00/500.00/10 min, in that order.

## How to verify

```sh
mvn test   # JUnit 5, jqwik and TopologyTestDriver tests
```

## Layout

| Package | Content |
|---|---|
| `domain` | Pure Java 21 rules, value objects and the sealed `DomainEvent` interface with `FraudAlert`. |
| `application` | The `FraudDetector` use case and the inbound/outbound ports. |
| `adapters` | The Kafka Streams topology (`messaging`) and the console publisher (`console`). |
| `bootstrap` | Default rules and wiring. |

Dependencies point inward; ArchUnit tests in `src/test` enforce the layer rules.

## Security

See [docs/SECURITY.md](docs/SECURITY.md).

## Licence

MIT.
