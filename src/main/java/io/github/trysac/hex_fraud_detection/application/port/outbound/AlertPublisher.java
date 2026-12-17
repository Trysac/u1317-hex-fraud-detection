package io.github.trysac.hex_fraud_detection.application.port.outbound;

import io.github.trysac.hex_fraud_detection.domain.FraudAlert;

/**
 * Outbound port: publishes a fraud alert to whatever channel the adapter chooses (a Kafka topic,
 * the console, and so on).
 */
public interface AlertPublisher {

  /**
   * Publishes one alert.
   *
   * @param alert the alert to publish
   */
  void publish(FraudAlert alert);
}
