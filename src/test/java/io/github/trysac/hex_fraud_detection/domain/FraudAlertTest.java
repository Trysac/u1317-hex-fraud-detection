package io.github.trysac.hex_fraud_detection.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Tests of the fraud alert domain event. */
class FraudAlertTest {

  private static Transaction tx() {
    return new Transaction("tx-1", "card-1", new BigDecimal("1000.01"), Instant.EPOCH);
  }

  @Test
  void buildsAnAlertFromAViolation() {
    FraudAlert alert =
        FraudAlert.of(
            new RuleViolation("amount", "amount 1000.01 exceeds threshold 1000.00"),
            tx(),
            Instant.ofEpochSecond(42));
    assertEquals("amount:tx-1", alert.alertId());
    assertEquals("amount", alert.ruleId());
    assertEquals("tx-1", alert.transactionId());
    assertEquals("card-1", alert.cardId());
    assertEquals("amount 1000.01 exceeds threshold 1000.00", alert.evidence());
    assertEquals(Instant.ofEpochSecond(42), alert.detectedAt());
  }

  @Test
  void rejectsBlankFields() {
    IllegalArgumentException blankRule =
        assertThrows(
            IllegalArgumentException.class,
            () -> new FraudAlert("a", "", "tx-1", "card-1", "evidence", Instant.EPOCH));
    assertEquals("ruleId must not be blank", blankRule.getMessage());
    IllegalArgumentException blankCard =
        assertThrows(
            IllegalArgumentException.class,
            () -> new FraudAlert("a", "amount", "tx-1", " ", "evidence", Instant.EPOCH));
    assertEquals("cardId must not be blank", blankCard.getMessage());
    IllegalArgumentException blankAlert =
        assertThrows(
            IllegalArgumentException.class,
            () -> new FraudAlert("", "amount", "tx-1", "card-1", "evidence", Instant.EPOCH));
    assertEquals("alertId must not be blank", blankAlert.getMessage());
    IllegalArgumentException blankTx =
        assertThrows(
            IllegalArgumentException.class,
            () -> new FraudAlert("a", "amount", "", "card-1", "evidence", Instant.EPOCH));
    assertEquals("transactionId must not be blank", blankTx.getMessage());
  }

  @Test
  void rejectsTooLongEvidence() {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class,
            () -> new FraudAlert("a", "amount", "tx-1", "card-1", "e".repeat(201), Instant.EPOCH));
    assertEquals("evidence must not exceed 200 characters", error.getMessage());
  }

  @Test
  void rejectsBlankEvidenceAndNullDetection() {
    IllegalArgumentException blank =
        assertThrows(
            IllegalArgumentException.class,
            () -> new FraudAlert("a", "amount", "tx-1", "card-1", "", Instant.EPOCH));
    assertEquals("evidence must not be blank", blank.getMessage());
    assertThrows(
        NullPointerException.class,
        () -> new FraudAlert("a", "amount", "tx-1", "card-1", "evidence", null));
  }

  @Test
  void rejectsBlankRuleViolations() {
    IllegalArgumentException blankRule =
        assertThrows(IllegalArgumentException.class, () -> new RuleViolation("", "evidence"));
    assertEquals("ruleId must not be blank", blankRule.getMessage());
    IllegalArgumentException blankEvidence =
        assertThrows(IllegalArgumentException.class, () -> new RuleViolation("amount", " "));
    assertEquals("evidence must not be blank", blankEvidence.getMessage());
    IllegalArgumentException longEvidence =
        assertThrows(
            IllegalArgumentException.class, () -> new RuleViolation("amount", "e".repeat(201)));
    assertEquals("evidence must not exceed 200 characters", longEvidence.getMessage());
  }
}
