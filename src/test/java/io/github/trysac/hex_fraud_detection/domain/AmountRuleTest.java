package io.github.trysac.hex_fraud_detection.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests of the amount rule. */
class AmountRuleTest {

  private final AmountRule rule = new AmountRule(new AmountThreshold(new BigDecimal("1000.00")));

  private static Transaction tx(String amount) {
    return new Transaction("tx-1", "card-1", new BigDecimal(amount), Instant.EPOCH);
  }

  @Test
  void flagsAmountAboveTheThreshold() {
    Optional<RuleViolation> violation = rule.evaluate(tx("1000.01"), List.of());
    assertTrue(violation.isPresent());
    assertEquals("amount", violation.orElseThrow().ruleId());
    assertTrue(violation.orElseThrow().evidence().contains("1000.01"));
    assertTrue(violation.orElseThrow().evidence().contains("1000.00"));
  }

  @Test
  void doesNotFlagTheExactThreshold() {
    assertFalse(rule.evaluate(tx("1000.00"), List.of()).isPresent());
  }

  @Test
  void doesNotFlagAmountsBelowTheThreshold() {
    assertFalse(rule.evaluate(tx("999.99"), List.of()).isPresent());
  }

  @Test
  void rejectsNonPositiveThreshold() {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new AmountThreshold(new BigDecimal("0")));
    assertEquals("threshold must be positive", error.getMessage());
    assertThrows(IllegalArgumentException.class, () -> new AmountThreshold(null));
  }

  @Test
  void rejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> rule.evaluate(null, List.of()));
    assertThrows(NullPointerException.class, () -> rule.evaluate(tx("10.00"), null));
    assertThrows(NullPointerException.class, () -> new AmountRule(null));
  }
}
