package io.github.trysac.hex_fraud_detection.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * The domain event raised when a rule flags a transaction. Carries the rule id and the evidence.
 *
 * @param alertId the unique identifier of the alert, derived from the rule and the transaction
 * @param ruleId the identifier of the rule that flagged the transaction
 * @param transactionId the flagged transaction
 * @param cardId the card of the flagged transaction
 * @param evidence the human-readable proof, at most 200 characters
 * @param detectedAt the instant at which the use case detected the fraud
 */
public record FraudAlert(
    String alertId,
    String ruleId,
    String transactionId,
    String cardId,
    String evidence,
    Instant detectedAt)
    implements DomainEvent {

  private static final int MAX_EVIDENCE_LENGTH = 200;

  /** Compact constructor enforcing the invariants of an alert. */
  public FraudAlert {
    if (alertId == null || alertId.isBlank()) {
      throw new IllegalArgumentException("alertId must not be blank");
    }
    if (ruleId == null || ruleId.isBlank()) {
      throw new IllegalArgumentException("ruleId must not be blank");
    }
    if (transactionId == null || transactionId.isBlank()) {
      throw new IllegalArgumentException("transactionId must not be blank");
    }
    if (cardId == null || cardId.isBlank()) {
      throw new IllegalArgumentException("cardId must not be blank");
    }
    if (evidence == null || evidence.isBlank()) {
      throw new IllegalArgumentException("evidence must not be blank");
    }
    if (evidence.length() > MAX_EVIDENCE_LENGTH) {
      throw new IllegalArgumentException("evidence must not exceed 200 characters");
    }
    Objects.requireNonNull(detectedAt, "detectedAt");
  }

  /**
   * Builds the alert for one violation of one transaction.
   *
   * @param violation the violation detected by a rule
   * @param transaction the flagged transaction
   * @param detectedAt the instant of detection (injected clock)
   * @return the alert carrying the rule id and the evidence
   */
  public static FraudAlert of(
      RuleViolation violation, Transaction transaction, Instant detectedAt) {
    Objects.requireNonNull(violation, "violation");
    Objects.requireNonNull(transaction, "transaction");
    return new FraudAlert(
        violation.ruleId() + ":" + transaction.transactionId(),
        violation.ruleId(),
        transaction.transactionId(),
        transaction.cardId(),
        violation.evidence(),
        detectedAt);
  }
}
