package io.github.trysac.hex_fraud_detection.bootstrap;

import io.github.trysac.hex_fraud_detection.adapters.messaging.FraudDetectionTopology;
import io.github.trysac.hex_fraud_detection.application.FraudDetector;
import io.github.trysac.hex_fraud_detection.application.port.outbound.AlertPublisher;
import io.github.trysac.hex_fraud_detection.domain.AmountRule;
import io.github.trysac.hex_fraud_detection.domain.AmountThreshold;
import io.github.trysac.hex_fraud_detection.domain.FraudRule;
import io.github.trysac.hex_fraud_detection.domain.PatternRule;
import io.github.trysac.hex_fraud_detection.domain.RuleSettings;
import io.github.trysac.hex_fraud_detection.domain.VelocityRule;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.apache.kafka.streams.Topology;

/**
 * Bootstrap wiring: the default rule set, the use case and the Kafka Streams topology. Only this
 * package knows every layer; the domain and the application remain free of frameworks.
 */
public final class FraudDetectionFactory {

  private FraudDetectionFactory() {}

  /**
   * Returns the default rule set: velocity (5 transactions per 60 seconds), amount (threshold
   * 1000.00) and pattern (test charge under 1.00 followed by a charge over 500.00 within 10
   * minutes).
   *
   * @return the default rules, in evaluation order
   */
  public static List<FraudRule> defaultRules() {
    return List.of(
        new VelocityRule(new RuleSettings(5, Duration.ofSeconds(60))),
        new AmountRule(new AmountThreshold(new BigDecimal("1000.00"))),
        new PatternRule(new BigDecimal("1.00"), new BigDecimal("500.00"), Duration.ofMinutes(10)));
  }

  /**
   * Wires the fraud detection use case with the default rules.
   *
   * @param publisher the outbound port that publishes the raised alerts
   * @param clock the injected clock used as the detection instant
   * @return the use case
   */
  public static FraudDetector fraudDetector(AlertPublisher publisher, Clock clock) {
    return new FraudDetector(defaultRules(), publisher, clock);
  }

  /**
   * Builds the Kafka Streams topology driving the given use case.
   *
   * @param detector the use case the topology drives
   * @return the topology reading {@code transactions} and writing {@code fraud-alerts}
   */
  public static Topology topology(FraudDetector detector) {
    return FraudDetectionTopology.build(Objects.requireNonNull(detector, "detector"));
  }
}
