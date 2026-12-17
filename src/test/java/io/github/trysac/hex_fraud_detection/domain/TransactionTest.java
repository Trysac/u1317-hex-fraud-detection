package io.github.trysac.hex_fraud_detection.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Tests of the transaction value object. */
class TransactionTest {

  private static Transaction tx(String id, String card, String amount) {
    return new Transaction(id, card, new BigDecimal(amount), Instant.EPOCH);
  }

  @Test
  void acceptsAValidTransaction() {
    Transaction transaction = tx("tx-1", "card-1", "10.00");
    assertEquals("tx-1", transaction.transactionId());
    assertEquals("card-1", transaction.cardId());
    assertEquals(0, new BigDecimal("10.00").compareTo(transaction.amount()));
    assertEquals(Instant.EPOCH, transaction.timestamp());
  }

  @Test
  void rejectsBlankTransactionId() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> tx(" ", "card-1", "10.00"));
    assertEquals("transactionId must not be blank", error.getMessage());
  }

  @Test
  void rejectsTooLongTransactionId() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> tx("x".repeat(65), "card-1", "10.00"));
    assertEquals("transactionId must not exceed 64 characters", error.getMessage());
  }

  @Test
  void rejectsBlankCardId() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> tx("tx-1", "", "10.00"));
    assertEquals("cardId must not be blank", error.getMessage());
  }

  @Test
  void rejectsTooLongCardId() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> tx("tx-1", "c".repeat(65), "10.00"));
    assertEquals("cardId must not exceed 64 characters", error.getMessage());
  }

  @Test
  void rejectsNonPositiveAmount() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> tx("tx-1", "card-1", "0.00"));
    assertEquals("amount must be positive", error.getMessage());
    assertThrows(IllegalArgumentException.class, () -> tx("tx-1", "card-1", "-1.00"));
    assertThrows(
        IllegalArgumentException.class,
        () -> new Transaction("tx-1", "card-1", null, Instant.EPOCH));
  }

  @Test
  void rejectsNullTimestamp() {
    assertThrows(
        NullPointerException.class,
        () -> new Transaction("tx-1", "card-1", new BigDecimal("10.00"), null));
  }
}
