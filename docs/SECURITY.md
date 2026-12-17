# Security notes

## Threat model

`io.github.trysac:hex-fraud-detection` is a library. The `domain` and `application` packages perform
no I/O; only `adapters.messaging` builds a Kafka Streams `Topology` (it does not start it) and
`adapters.console` writes alerts to a `PrintStream`.

Defended:

- Input validation. `Transaction`, `FraudAlert`, `RuleViolation`, `RuleSettings`, `AmountThreshold`
  and `PatternRule` reject blank, null or non-positive input in their constructors with
  `IllegalArgumentException` or `NullPointerException`.
- Size limits. Identifiers are capped at 64 characters, evidence and rule violations at 200
  characters, encoded topic records at 512 characters. `Codecs` rejects oversized records and wrong
  field counts with `IllegalArgumentException`.
- No injection surface. The library does not start a shell, does not use `ObjectInputStream` and does
  not reflect on untrusted input.
- Deterministic time. The detection instant comes from an injected `Clock`; the domain never reads the
  wall clock.

Not defended:

- Kafka transport security, authentication and authorisation, which are configured on the client the
  caller builds, not by this library.
- Encryption at rest of the state store or the topics.
- Log confidentiality. `ConsoleAlertPublisher` prints the card id, transaction id and evidence (which
  includes amounts) to the `PrintStream` it is given.
- Denial of service. Per-card history is capped at 100 entries with a 10-minute retention window, but
  the size and rate of incoming records are the caller's responsibility.
- Proof of sender. The codecs validate format only; they do not authenticate the producer.

## Publishing

Releases are git tags; publishing to Maven Central needs a namespace account and a signing key,
which are never stored in the repository.

To report a vulnerability, see [SECURITY.md](../SECURITY.md).
