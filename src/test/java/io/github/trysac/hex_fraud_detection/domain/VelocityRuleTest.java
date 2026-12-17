package io.github.trysac.hex_fraud_detection.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests of the velocity rule, without Kafka. */
class VelocityRuleTest {

  private final VelocityRule rule = new VelocityRule(new RuleSettings(5, Duration.ofSeconds(60)));

  private static Transaction tx(String card, String id, long epochSeconds) {
    return new Transaction(id, card, new BigDecimal("10.00"), Instant.ofEpochSecond(epochSeconds));
  }

  @Test
  void flagsTheSixthTransactionInsideTheWindow() {
    List<Transaction> history =
        List.of(
            tx("card-1", "tx-1", 0),
            tx("card-1", "tx-2", 10),
            tx("card-1", "tx-3", 20),
            tx("card-1", "tx-4", 30),
            tx("card-1", "tx-5", 40));
    Optional<RuleViolation> violation = rule.evaluate(tx("card-1", "tx-6", 45), history);
    assertTrue(violation.isPresent());
    assertEquals("velocity", violation.orElseThrow().ruleId());
    assertTrue(violation.orElseThrow().evidence().contains("6 transactions of card card-1"));
  }

  @Test
  void doesNotFlagTheSixthTransaction61SecondsLater() {
    List<Transaction> history =
        List.of(
            tx("card-1", "tx-1", 0),
            tx("card-1", "tx-2", 10),
            tx("card-1", "tx-3", 20),
            tx("card-1", "tx-4", 30),
            tx("card-1", "tx-5", 40));
    assertFalse(rule.evaluate(tx("card-1", "tx-6", 101), history).isPresent());
  }

  @Test
  void flagsTheSixthTransactionExactlyAtTheWindowEdge() {
    List<Transaction> history =
        List.of(
            tx("card-1", "tx-1", 0),
            tx("card-1", "tx-2", 10),
            tx("card-1", "tx-3", 20),
            tx("card-1", "tx-4", 30),
            tx("card-1", "tx-5", 40));
    assertTrue(rule.evaluate(tx("card-1", "tx-6", 60), history).isPresent());
  }

  @Test
  void ignoresTransactionsOfOtherCards() {
    List<Transaction> history =
        List.of(
            tx("card-2", "tx-1", 0),
            tx("card-2", "tx-2", 10),
            tx("card-2", "tx-3", 20),
            tx("card-2", "tx-4", 30),
            tx("card-2", "tx-5", 40));
    assertFalse(rule.evaluate(tx("card-1", "tx-6", 45), history).isPresent());
  }

  @Test
  void flagsAnOutOfOrderEventInsideTheGraceWindow() {
    List<Transaction> history =
        List.of(
            tx("card-1", "tx-1", 1000),
            tx("card-1", "tx-2", 1010),
            tx("card-1", "tx-3", 1020),
            tx("card-1", "tx-4", 1030),
            tx("card-1", "tx-5", 1040));
    assertTrue(rule.evaluate(tx("card-1", "tx-6", 1015), history).isPresent());
  }

  @Test
  void rejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> rule.evaluate(null, List.of()));
    assertThrows(NullPointerException.class, () -> rule.evaluate(tx("card-1", "tx-1", 0), null));
    assertThrows(NullPointerException.class, () -> new VelocityRule(null));
  }
}
