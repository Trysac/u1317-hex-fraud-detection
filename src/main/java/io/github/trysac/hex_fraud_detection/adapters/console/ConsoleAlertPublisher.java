package io.github.trysac.hex_fraud_detection.adapters.console;

import io.github.trysac.hex_fraud_detection.application.port.outbound.AlertPublisher;
import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import java.io.PrintStream;
import java.util.Objects;

/**
 * An outbound adapter that prints every fraud alert to a stream, for demos and local runs. It never
 * prints card numbers or amounts beyond what the alert evidence already carries.
 */
public final class ConsoleAlertPublisher implements AlertPublisher {

  private final PrintStream out;

  /** Creates a publisher writing to {@code System.out}. */
  public ConsoleAlertPublisher() {
    this(System.out);
  }

  /**
   * Creates a publisher writing to the given stream.
   *
   * @param out the stream to print alerts to
   */
  public ConsoleAlertPublisher(PrintStream out) {
    this.out = Objects.requireNonNull(out, "out");
  }

  @Override
  public void publish(FraudAlert alert) {
    Objects.requireNonNull(alert, "alert");
    out.println(
        "FRAUD ALERT "
            + alert.ruleId()
            + " card "
            + alert.cardId()
            + " transaction "
            + alert.transactionId()
            + ": "
            + alert.evidence());
  }
}
