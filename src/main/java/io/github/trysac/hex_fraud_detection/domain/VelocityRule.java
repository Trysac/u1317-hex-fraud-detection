package io.github.trysac.hex_fraud_detection.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Flags a card that transacts more than the configured limit inside the configured window. The
 * window is order-insensitive (a prior transaction counts when it is within the window in either
 * direction), so an event arriving late inside the grace window is still detected.
 *
 * <p>With limit {@code 5} and window {@code 60} seconds the 6th transaction of one card inside the
 * window is flagged; the 6th transaction 61 seconds later is not.
 */
public final class VelocityRule implements FraudRule {

  /** The stable identifier of this rule, for example {@code "velocity"}. */
  public static final String RULE_ID = "velocity";

  private final RuleSettings settings;

  /**
   * Creates a velocity rule.
   *
   * @param settings the limit and the window, both strictly positive
   */
  public VelocityRule(RuleSettings settings) {
    this.settings = Objects.requireNonNull(settings, "settings");
  }

  @Override
  public String id() {
    return RULE_ID;
  }

  @Override
  public Optional<RuleViolation> evaluate(Transaction current, List<Transaction> history) {
    Objects.requireNonNull(current, "current");
    Objects.requireNonNull(history, "history");
    long windowMillis = settings.window().toMillis();
    long count = 0;
    for (Transaction prior : history) {
      long delta = Math.abs(prior.timestamp().toEpochMilli() - current.timestamp().toEpochMilli());
      if (prior.cardId().equals(current.cardId()) && delta <= windowMillis) {
        count++;
      }
    }
    if (count >= settings.limit()) {
      String evidence =
          (count + 1)
              + " transactions of card "
              + current.cardId()
              + " within "
              + settings.window();
      return Optional.of(new RuleViolation(RULE_ID, evidence));
    }
    return Optional.empty();
  }
}
