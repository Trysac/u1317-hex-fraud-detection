package io.github.trysac.hex_fraud_detection.adapters.console;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Tests of the console adapter. */
class ConsoleAlertPublisherTest {

  @Test
  void printsTheAlert() {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    ConsoleAlertPublisher publisher =
        new ConsoleAlertPublisher(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    publisher.publish(
        new FraudAlert(
            "amount:tx-1",
            "amount",
            "tx-1",
            "card-1",
            "amount 1000.01 exceeds threshold 1000.00",
            Instant.EPOCH));
    String printed = buffer.toString(StandardCharsets.UTF_8);
    assertTrue(printed.contains("FRAUD ALERT amount card card-1 transaction tx-1"));
    assertTrue(printed.contains("amount 1000.01 exceeds threshold 1000.00"));
  }

  @Test
  void rejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> new ConsoleAlertPublisher(null));
    ConsoleAlertPublisher publisher = new ConsoleAlertPublisher();
    assertThrows(NullPointerException.class, () -> publisher.publish(null));
  }
}
