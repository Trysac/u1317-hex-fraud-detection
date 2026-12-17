package io.github.trysac.hex_fraud_detection.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Flags a transaction whose amount exceeds the configured threshold. With threshold {@code 1000.00}
 * the amount {@code 1000.01} is flagged and {@code 1000.00} is not.
 */
public final class AmountRule implements FraudRule {

  /** The stable identifier of this rule. */
  public static final String RULE_ID = "amount";

  private final AmountThreshold threshold;

  /**
   * Creates an amount rule.
   *
   * @param threshold the threshold above which a transaction is flagged, strictly positive
   */
  public AmountRule(AmountThreshold threshold) {
    this.threshold = Objects.requireNonNull(threshold, "threshold");
  }

  @Override
  public String id() {
    return RULE_ID;
  }

  @Override
  public Optional<RuleViolation> evaluate(Transaction current, List<Transaction> history) {
    Objects.requireNonNull(current, "current");
    Objects.requireNonNull(history, "history");
    if (current.amount().compareTo(threshold.value()) > 0) {
      String evidence =
          "amount "
              + current.amount().toPlainString()
              + " exceeds threshold "
              + threshold.value().toPlainString();
      return Optional.of(new RuleViolation(RULE_ID, evidence));
    }
    return Optional.empty();
  }
}
