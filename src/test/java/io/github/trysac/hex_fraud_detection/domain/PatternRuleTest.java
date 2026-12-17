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

/** Tests of the card-testing pattern rule. */
class PatternRuleTest {

  private final PatternRule rule =
      new PatternRule(new BigDecimal("1.00"), new BigDecimal("500.00"), Duration.ofMinutes(10));

  private static Transaction tx(String id, String amount, long epochSeconds) {
    return new Transaction(
        id, "card-1", new BigDecimal(amount), Instant.ofEpochSecond(epochSeconds));
  }

  @Test
  void flagsATestChargeFollowedByALargeChargeWithin10Minutes() {
    List<Transaction> history = List.of(tx("tx-1", "0.50", 0));
    Optional<RuleViolation> violation = rule.evaluate(tx("tx-2", "750.00", 540), history);
    assertTrue(violation.isPresent());
    assertEquals("pattern", violation.orElseThrow().ruleId());
    assertTrue(violation.orElseThrow().evidence().contains("750.00"));
    assertTrue(violation.orElseThrow().evidence().contains("0.50"));
  }

  @Test
  void doesNotFlagALargeCharge11MinutesLater() {
    List<Transaction> history = List.of(tx("tx-1", "0.50", 0));
    assertFalse(rule.evaluate(tx("tx-2", "750.00", 660), history).isPresent());
  }

  @Test
  void doesNotFlagWhenTheFirstChargeIsNotSmall() {
    List<Transaction> history = List.of(tx("tx-1", "1.00", 0));
    assertFalse(rule.evaluate(tx("tx-2", "750.00", 60), history).isPresent());
  }

  @Test
  void doesNotFlagWhenTheSecondChargeIsNotLarge() {
    List<Transaction> history = List.of(tx("tx-1", "0.50", 0));
    assertFalse(rule.evaluate(tx("tx-2", "500.00", 60), history).isPresent());
  }

  @Test
  void doesNotFlagWhenTheTestChargeHappensAfterTheLargeCharge() {
    List<Transaction> history = List.of(tx("tx-1", "0.50", 60));
    assertFalse(rule.evaluate(tx("tx-2", "750.00", 0), history).isPresent());
  }

  @Test
  void ignoresTestChargesOfOtherCards() {
    Transaction other =
        new Transaction("tx-9", "card-2", new BigDecimal("0.50"), Instant.ofEpochSecond(0));
    assertFalse(rule.evaluate(tx("tx-2", "750.00", 60), List.of(other)).isPresent());
  }

  @Test
  void rejectsInvalidSettings() {
    IllegalArgumentException zeroSmall =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new PatternRule(BigDecimal.ZERO, new BigDecimal("500.00"), Duration.ofMinutes(10)));
    assertEquals("smallChargeLimit must be positive", zeroSmall.getMessage());
    IllegalArgumentException zeroLarge =
        assertThrows(
            IllegalArgumentException.class,
            () -> new PatternRule(new BigDecimal("1.00"), BigDecimal.ZERO, Duration.ofMinutes(10)));
    assertEquals("largeChargeThreshold must be positive", zeroLarge.getMessage());
    IllegalArgumentException zeroWindow =
        assertThrows(
            IllegalArgumentException.class,
            () -> new PatternRule(new BigDecimal("1.00"), new BigDecimal("500.00"), Duration.ZERO));
    assertEquals("window must be positive", zeroWindow.getMessage());
    assertThrows(
        NullPointerException.class,
        () -> new PatternRule(null, new BigDecimal("500.00"), Duration.ofMinutes(10)));
  }

  @Test
  void rejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> rule.evaluate(null, List.of()));
    assertThrows(NullPointerException.class, () -> rule.evaluate(tx("tx-2", "750.00", 0), null));
  }
}
