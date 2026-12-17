package io.github.trysac.hex_fraud_detection.adapters.messaging;

import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import io.github.trysac.hex_fraud_detection.domain.Transaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Encodes and decodes the records of the Kafka topics. The wire format is a pipe-separated list of
 * fields; every input is size-limited and malformed input is rejected with an {@link
 * IllegalArgumentException}.
 */
public final class Codecs {

  private static final int MAX_LENGTH = 512;
  private static final String FIELD_SPLIT = "\\|";

  private Codecs() {}

  /**
   * Encodes a transaction as {@code transactionId|cardId|amount|epochMillis}.
   *
   * @param tx the transaction to encode
   * @return the encoded record
   */
  public static String encodeTransaction(Transaction tx) {
    return String.join(
        "|",
        tx.transactionId(),
        tx.cardId(),
        tx.amount().toPlainString(),
        Long.toString(tx.timestamp().toEpochMilli()));
  }

  /**
   * Decodes a transaction record.
   *
   * @param encoded the encoded record, at most 512 characters
   * @return the decoded transaction
   * @throws IllegalArgumentException when the record is malformed or too long
   */
  public static Transaction decodeTransaction(String encoded) {
    List<String> fields = fields(encoded, 4);
    return new Transaction(
        fields.get(0),
        fields.get(1),
        parseDecimal(fields.get(2)),
        Instant.ofEpochMilli(parseMillis(fields.get(3))));
  }

  /**
   * Encodes a fraud alert as {@code alertId|ruleId|transactionId|cardId|evidence|epochMillis}.
   *
   * @param alert the alert to encode
   * @return the encoded record
   */
  public static String encodeAlert(FraudAlert alert) {
    return String.join(
        "|",
        alert.alertId(),
        alert.ruleId(),
        alert.transactionId(),
        alert.cardId(),
        alert.evidence(),
        Long.toString(alert.detectedAt().toEpochMilli()));
  }

  /**
   * Decodes a fraud alert record.
   *
   * @param encoded the encoded record, at most 512 characters
   * @return the decoded alert
   * @throws IllegalArgumentException when the record is malformed or too long
   */
  public static FraudAlert decodeAlert(String encoded) {
    List<String> fields = fields(encoded, 6);
    return new FraudAlert(
        fields.get(0),
        fields.get(1),
        fields.get(2),
        fields.get(3),
        fields.get(4),
        Instant.ofEpochMilli(parseMillis(fields.get(5))));
  }

  private static List<String> fields(String encoded, int expected) {
    if (encoded == null) {
      throw new IllegalArgumentException("encoded record must not be null");
    }
    if (encoded.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("encoded record exceeds 512 characters");
    }
    String[] parts = encoded.split(FIELD_SPLIT, -1);
    if (parts.length != expected) {
      throw new IllegalArgumentException("expected " + expected + " fields, got " + parts.length);
    }
    return List.of(parts);
  }

  private static BigDecimal parseDecimal(String raw) {
    try {
      return new BigDecimal(raw);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("invalid amount: " + raw, e);
    }
  }

  private static long parseMillis(String raw) {
    try {
      return Long.parseLong(raw);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("invalid epoch millis: " + raw, e);
    }
  }
}
