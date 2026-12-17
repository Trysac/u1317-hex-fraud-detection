# Architecture

## Layers

The build is one Maven module; the four hexagonal layers are top-level packages under
`io.github.trysac.hex_fraud_detection`:

- `domain` — pure Java 21: records, a sealed `DomainEvent` interface and the rules. No framework
  import at all; depends only on the JDK.
- `application` — the `FraudDetector` use case plus the inbound port `EvaluateTransactionUseCase`
  and the outbound port `AlertPublisher`, both interfaces. Imports only the domain and the JDK.
- `adapters` — inbound and outbound adapters: `adapters.messaging` (the Kafka Streams topology)
  and `adapters.console` (a console publisher).
- `bootstrap` — the default rule set and the wiring; the only package allowed to know every layer.

Dependencies always point inward. ArchUnit tests in
`src/test/java/.../architecture/LayerRulesTest.java` enforce the rules on the main sources: the
 domain is framework-free and JDK-only, the application depends only on the domain, the core never
 calls adapters, and everything in a `port` package is an interface.

## Event handling

Rules return a `RuleViolation`; the use case turns each violation into a `FraudAlert` domain event
(sealed `DomainEvent` interface, one permitted record) with the rule id and the evidence, publishes
it through the `AlertPublisher` port and returns it to the caller. The detection instant comes from
an injected `Clock`, so tests are deterministic.

## Kafka Streams adapter

The topology reads `transactions` and writes one `FraudAlert` per flagged transaction to
`fraud-alerts`. It keeps a bounded per-card history in a state store: entries older than 10 minutes
are pruned and the history is capped at 100 entries per card. The history is order-insensitive, so
an event arriving out of order (for example 30 seconds late inside a 60-second grace window) is
still detected. Wire records are pipe-separated and size-limited (512 characters); malformed
records are rejected with `IllegalArgumentException`.

## Limits

- Transaction and card identifiers: at most 64 characters.
- Evidence and rule violations: at most 200 characters.
- Encoded topic records: at most 512 characters.
- Per-card history in the adapter: at most 100 entries, 10-minute retention.

## Out of scope

Machine-learning scoring, case management, a UI and real card data.
