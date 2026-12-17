package io.github.trysac.hex_fraud_detection.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * An immutable card transaction. A value object: it validates itself in its compact constructor and
 * never exposes mutable state.
 *
 * @param transactionId the unique identifier of the transaction, at most 64 characters
 * @param cardId the identifier of the card, at most 64 characters
 * @param amount the charged amount, strictly positive
 * @param timestamp the instant at which the charge happened
 */
public record Transaction(
    String transactionId, String cardId, BigDecimal amount, Instant timestamp) {

  private static final int MAX_ID_LENGTH = 64;

  /** Compact constructor enforcing the invariants of a transaction. */
  public Transaction {
    if (transactionId == null || transactionId.isBlank()) {
      throw new IllegalArgumentException("transactionId must not be blank");
    }
    if (transactionId.length() > MAX_ID_LENGTH) {
      throw new IllegalArgumentException("transactionId must not exceed 64 characters");
    }
    if (cardId == null || cardId.isBlank()) {
      throw new IllegalArgumentException("cardId must not be blank");
    }
    if (cardId.length() > MAX_ID_LENGTH) {
      throw new IllegalArgumentException("cardId must not exceed 64 characters");
    }
    if (amount == null || amount.signum() <= 0) {
      throw new IllegalArgumentException("amount must be positive");
    }
    Objects.requireNonNull(timestamp, "timestamp");
  }
}
