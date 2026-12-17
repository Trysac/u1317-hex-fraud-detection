package io.github.trysac.hex_fraud_detection.application;

import io.github.trysac.hex_fraud_detection.application.port.inbound.EvaluateTransactionUseCase;
import io.github.trysac.hex_fraud_detection.application.port.outbound.AlertPublisher;
import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import io.github.trysac.hex_fraud_detection.domain.FraudRule;
import io.github.trysac.hex_fraud_detection.domain.Transaction;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The fraud detection use case: it runs every configured rule over one transaction and turns each
 * violation into a {@link FraudAlert} domain event, published through the outbound port.
 */
public final class FraudDetector implements EvaluateTransactionUseCase {

  private final List<FraudRule> rules;
  private final AlertPublisher publisher;
  private final Clock clock;

  /**
   * Creates the use case.
   *
   * @param rules the fraud rules to evaluate, in order
   * @param publisher the outbound port that publishes the raised alerts
   * @param clock the injected clock used as the detection instant
   */
  public FraudDetector(List<FraudRule> rules, AlertPublisher publisher, Clock clock) {
    this.rules = List.copyOf(Objects.requireNonNull(rules, "rules"));
    this.publisher = Objects.requireNonNull(publisher, "publisher");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public List<FraudAlert> evaluate(Transaction current, List<Transaction> history) {
    Objects.requireNonNull(current, "current");
    List<Transaction> prior = List.copyOf(Objects.requireNonNull(history, "history"));
    List<FraudAlert> alerts = new ArrayList<>();
    for (FraudRule rule : rules) {
      rule.evaluate(current, prior)
          .ifPresent(
              violation -> {
                FraudAlert alert = FraudAlert.of(violation, current, clock.instant());
                publisher.publish(alert);
                alerts.add(alert);
              });
    }
    return List.copyOf(alerts);
  }
}
