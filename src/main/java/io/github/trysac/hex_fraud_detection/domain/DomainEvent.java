package io.github.trysac.hex_fraud_detection.domain;

/** A domain event raised by the domain. Sealed: every event type is known at compile time. */
public sealed interface DomainEvent permits FraudAlert {}
