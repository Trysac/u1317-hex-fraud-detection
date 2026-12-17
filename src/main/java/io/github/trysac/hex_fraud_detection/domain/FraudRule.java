package io.github.trysac.hex_fraud_detection.domain;

import java.util.List;
import java.util.Optional;

/**
 * A fraud rule of the pure domain. Rules never touch Kafka, Spring or any other framework: they
 * only look at the current transaction and the prior transactions of the same card.
 */
public interface FraudRule {

  /**
   * Returns the stable identifier of this rule, for example {@code "velocity"}.
   *
   * @return the stable identifier of this rule
   */
  String id();

  /**
   * Evaluates the current transaction against the prior transactions of its card.
   *
   * @param current the transaction under evaluation
   * @param history the prior transactions of the same card, in any order
   * @return the violation when the rule flags the transaction, empty otherwise
   */
  Optional<RuleViolation> evaluate(Transaction current, List<Transaction> history);
}
