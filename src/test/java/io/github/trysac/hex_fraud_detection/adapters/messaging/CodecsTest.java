package io.github.trysac.hex_fraud_detection.adapters.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import io.github.trysac.hex_fraud_detection.domain.Transaction;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Tests of the topic codecs, including every error path. */
class CodecsTest {

  @Test
  void roundTripsATransaction() {
    Transaction tx =
        new Transaction("tx-1", "card-1", new BigDecimal("1000.01"), Instant.ofEpochMilli(42));
    Transaction decoded = Codecs.decodeTransaction(Codecs.encodeTransaction(tx));
    assertEquals(tx, decoded);
  }

  @Test
  void roundTripsAnAlert() {
    FraudAlert alert =
        new FraudAlert(
            "amount:tx-1",
            "amount",
            "tx-1",
            "card-1",
            "amount 1000.01 exceeds threshold 1000.00",
            Instant.ofEpochMilli(42));
    FraudAlert decoded = Codecs.decodeAlert(Codecs.encodeAlert(alert));
    assertEquals(alert, decoded);
  }

  @Test
  void rejectsNullRecords() {
    IllegalArgumentException txError =
        assertThrows(IllegalArgumentException.class, () -> Codecs.decodeTransaction(null));
    assertEquals("encoded record must not be null", txError.getMessage());
    IllegalArgumentException alertError =
        assertThrows(IllegalArgumentException.class, () -> Codecs.decodeAlert(null));
    assertEquals("encoded record must not be null", alertError.getMessage());
  }

  @Test
  void rejectsTooLongRecords() {
    String tooLong = "x".repeat(513);
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> Codecs.decodeTransaction(tooLong));
    assertEquals("encoded record exceeds 512 characters", error.getMessage());
  }

  @Test
  void rejectsRecordsWithTheWrongFieldCount() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> Codecs.decodeTransaction("a|b|1.00"));
    assertEquals("expected 4 fields, got 3", error.getMessage());
    assertThrows(IllegalArgumentException.class, () -> Codecs.decodeAlert("a|b|c|d|e"));
  }

  @Test
  void rejectsMalformedNumbers() {
    IllegalArgumentException amount =
        assertThrows(IllegalArgumentException.class, () -> Codecs.decodeTransaction("a|b|abc|42"));
    assertEquals("invalid amount: abc", amount.getMessage());
    IllegalArgumentException millis =
        assertThrows(
            IllegalArgumentException.class, () -> Codecs.decodeTransaction("a|b|1.00|xyz"));
    assertEquals("invalid epoch millis: xyz", millis.getMessage());
    IllegalArgumentException alertMillis =
        assertThrows(IllegalArgumentException.class, () -> Codecs.decodeAlert("a|b|c|d|e|nope"));
    assertEquals("invalid epoch millis: nope", alertMillis.getMessage());
  }
}
