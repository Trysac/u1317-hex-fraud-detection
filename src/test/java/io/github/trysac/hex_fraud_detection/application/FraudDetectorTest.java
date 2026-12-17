package io.github.trysac.hex_fraud_detection.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_fraud_detection.application.port.outbound.AlertPublisher;
import io.github.trysac.hex_fraud_detection.domain.AmountRule;
import io.github.trysac.hex_fraud_detection.domain.AmountThreshold;
import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import io.github.trysac.hex_fraud_detection.domain.FraudRule;
import io.github.trysac.hex_fraud_detection.domain.RuleSettings;
import io.github.trysac.hex_fraud_detection.domain.Transaction;
import io.github.trysac.hex_fraud_detection.domain.VelocityRule;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the use case with hand-written fakes of the ports. */
class FraudDetectorTest {

  private static final Clock CLOCK = Clock.fixed(Instant.ofEpochSecond(5000), ZoneOffset.UTC);

  private static final class CollectingPublisher implements AlertPublisher {
    final List<FraudAlert> published = new ArrayList<>();

    @Override
    public void publish(FraudAlert alert) {
      published.add(alert);
    }
  }

  private static Transaction tx(String id, String amount, long epochSeconds) {
    return new Transaction(
        id, "card-1", new BigDecimal(amount), Instant.ofEpochSecond(epochSeconds));
  }

  @Test
  void raisesOneAlertPerFlaggingRule() {
    CollectingPublisher publisher = new CollectingPublisher();
    List<FraudRule> rules =
        List.of(
            new VelocityRule(new RuleSettings(5, Duration.ofSeconds(60))),
            new AmountRule(new AmountThreshold(new BigDecimal("1000.00"))));
    FraudDetector detector = new FraudDetector(rules, publisher, CLOCK);
    List<Transaction> history =
        List.of(
            tx("tx-1", "10.00", 0),
            tx("tx-2", "10.00", 1),
            tx("tx-3", "10.00", 2),
            tx("tx-4", "10.00", 3),
            tx("tx-5", "10.00", 4));
    List<FraudAlert> alerts = detector.evaluate(tx("tx-6", "2000.00", 5), history);
    assertEquals(
        List.of("velocity:tx-6", "amount:tx-6"), alerts.stream().map(FraudAlert::alertId).toList());
    assertEquals(2, publisher.published.size());
    assertEquals(Instant.ofEpochSecond(5000), alerts.get(0).detectedAt());
    assertEquals("card-1", alerts.get(0).cardId());
  }

  @Test
  void raisesNoAlertForACleanTransaction() {
    CollectingPublisher publisher = new CollectingPublisher();
    FraudDetector detector =
        new FraudDetector(
            List.of(new AmountRule(new AmountThreshold(new BigDecimal("1000.00")))),
            publisher,
            CLOCK);
    List<FraudAlert> alerts = detector.evaluate(tx("tx-1", "10.00", 0), List.of());
    assertEquals(List.of(), alerts);
    assertEquals(0, publisher.published.size());
  }

  @Test
  void rejectsNullArguments() {
    FraudDetector detector = new FraudDetector(List.of(), alert -> {}, CLOCK);
    assertThrows(NullPointerException.class, () -> detector.evaluate(null, List.of()));
    assertThrows(NullPointerException.class, () -> detector.evaluate(tx("tx-1", "10.00", 0), null));
    assertThrows(NullPointerException.class, () -> new FraudDetector(null, alert -> {}, CLOCK));
    assertThrows(NullPointerException.class, () -> new FraudDetector(List.of(), null, CLOCK));
    assertThrows(NullPointerException.class, () -> new FraudDetector(List.of(), alert -> {}, null));
  }
}
