package io.github.trysac.hex_fraud_detection.application.port.inbound;

import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import io.github.trysac.hex_fraud_detection.domain.Transaction;
import java.util.List;

/**
 * Inbound port: evaluate one transaction against the configured fraud rules. Adapters drive the
 * domain exclusively through this port.
 */
public interface EvaluateTransactionUseCase {

  /**
   * Evaluates the current transaction against the prior transactions of its card.
   *
   * @param current the transaction under evaluation
   * @param history the prior transactions of the same card, in any order
   * @return one {@link FraudAlert} per rule that flags the transaction, in rule order
   */
  List<FraudAlert> evaluate(Transaction current, List<Transaction> history);
}
