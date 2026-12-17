package io.github.trysac.hex_fraud_detection.domain;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Flags the known card-testing pattern: a small test charge under {@code smallChargeLimit} followed
 * by a charge over {@code largeChargeThreshold} within {@code window}. With the defaults {@code
 * 1.00}, {@code 500.00} and 10 minutes, a charge of {@code 0.50} followed by a charge of {@code
 * 750.00} nine minutes later is flagged.
 */
public final class PatternRule implements FraudRule {

  /** The stable identifier of this rule. */
  public static final String RULE_ID = "pattern";

  private final BigDecimal smallChargeLimit;
  private final BigDecimal largeChargeThreshold;
  private final Duration window;

  /**
   * Creates a pattern rule.
   *
   * @param smallChargeLimit a test charge is small below this limit, strictly positive
   * @param largeChargeThreshold a charge is large above this threshold, strictly positive
   * @param window the maximum time between the test charge and the large charge, strictly positive
   */
  public PatternRule(
      BigDecimal smallChargeLimit, BigDecimal largeChargeThreshold, Duration window) {
    Objects.requireNonNull(smallChargeLimit, "smallChargeLimit");
    Objects.requireNonNull(largeChargeThreshold, "largeChargeThreshold");
    Objects.requireNonNull(window, "window");
    if (smallChargeLimit.signum() <= 0) {
      throw new IllegalArgumentException("smallChargeLimit must be positive");
    }
    if (largeChargeThreshold.signum() <= 0) {
      throw new IllegalArgumentException("largeChargeThreshold must be positive");
    }
    if (window.isZero() || window.isNegative()) {
      throw new IllegalArgumentException("window must be positive");
    }
    this.smallChargeLimit = smallChargeLimit;
    this.largeChargeThreshold = largeChargeThreshold;
    this.window = window;
  }

  @Override
  public String id() {
    return RULE_ID;
  }

  @Override
  public Optional<RuleViolation> evaluate(Transaction current, List<Transaction> history) {
    Objects.requireNonNull(current, "current");
    Objects.requireNonNull(history, "history");
    if (current.amount().compareTo(largeChargeThreshold) <= 0) {
      return Optional.empty();
    }
    long windowMillis = window.toMillis();
    for (Transaction prior : history) {
      if (!prior.cardId().equals(current.cardId())) {
        continue;
      }
      long delta = current.timestamp().toEpochMilli() - prior.timestamp().toEpochMilli();
      boolean small = prior.amount().compareTo(smallChargeLimit) < 0;
      if (small && delta >= 0 && delta <= windowMillis) {
        String evidence =
            "charge "
                + current.amount().toPlainString()
                + " within "
                + window
                + " of test charge "
                + prior.amount().toPlainString();
        return Optional.of(new RuleViolation(RULE_ID, evidence));
      }
    }
    return Optional.empty();
  }
}
