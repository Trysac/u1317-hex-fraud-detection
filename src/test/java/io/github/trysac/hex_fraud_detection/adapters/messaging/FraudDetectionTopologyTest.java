package io.github.trysac.hex_fraud_detection.adapters.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_fraud_detection.bootstrap.FraudDetectionFactory;
import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import io.github.trysac.hex_fraud_detection.domain.Transaction;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Properties;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.state.KeyValueStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Integration tests of the Kafka Streams topology with {@code TopologyTestDriver}. */
class FraudDetectionTopologyTest {

  private TopologyTestDriver driver;
  private TestInputTopic<String, String> input;
  private TestOutputTopic<String, String> output;

  @BeforeEach
  void setUp() {
    driver =
        new TopologyTestDriver(
            FraudDetectionFactory.topology(
                FraudDetectionFactory.fraudDetector(
                    alert -> {}, Clock.fixed(Instant.ofEpochSecond(5000), ZoneOffset.UTC))),
            new Properties());
    input =
        driver.createInputTopic(
            FraudDetectionTopology.TRANSACTIONS_TOPIC,
            new StringSerializer(),
            new StringSerializer());
    output =
        driver.createOutputTopic(
            FraudDetectionTopology.ALERTS_TOPIC,
            new StringDeserializer(),
            new StringDeserializer());
  }

  @AfterEach
  void tearDown() {
    driver.close();
  }

  private void pipe(String card, String id, String amount, long epochSeconds) {
    Transaction tx =
        new Transaction(id, card, new BigDecimal(amount), Instant.ofEpochSecond(epochSeconds));
    input.pipeInput(card, Codecs.encodeTransaction(tx), Instant.ofEpochSecond(epochSeconds));
  }

  @Test
  void readsTransactionsAndWritesFraudAlerts() {
    assertEquals("transactions", FraudDetectionTopology.TRANSACTIONS_TOPIC);
    assertEquals("fraud-alerts", FraudDetectionTopology.ALERTS_TOPIC);
  }

  @Test
  void writesOneFraudAlertPerFlaggedTransaction() {
    pipe("card-1", "tx-1", "10.00", 0);
    pipe("card-1", "tx-2", "10.00", 10);
    pipe("card-1", "tx-3", "10.00", 20);
    pipe("card-1", "tx-4", "10.00", 30);
    pipe("card-1", "tx-5", "10.00", 40);
    assertTrue(output.isEmpty());
    pipe("card-1", "tx-6", "10.00", 45);
    FraudAlert alert = Codecs.decodeAlert(output.readKeyValue().value);
    assertEquals("velocity", alert.ruleId());
    assertEquals("tx-6", alert.transactionId());
    assertTrue(alert.evidence().contains("6 transactions of card card-1"));
    assertTrue(output.isEmpty());
  }

  @Test
  void detectsAnEventOutOfOrderBy30SecondsInsideTheGraceWindow() {
    pipe("card-1", "tx-1", "10.00", 1000);
    pipe("card-1", "tx-2", "10.00", 1010);
    pipe("card-1", "tx-3", "10.00", 1020);
    pipe("card-1", "tx-4", "10.00", 1030);
    pipe("card-1", "tx-5", "10.00", 1040);
    assertTrue(output.isEmpty());
    pipe("card-1", "tx-6", "10.00", 1015);
    FraudAlert alert = Codecs.decodeAlert(output.readKeyValue().value);
    assertEquals("velocity", alert.ruleId());
    assertTrue(output.isEmpty());
  }

  @Test
  void flagsAmountsAboveTheThreshold() {
    pipe("card-2", "tx-1", "1000.01", 0);
    FraudAlert alert = Codecs.decodeAlert(output.readKeyValue().value);
    assertEquals("amount", alert.ruleId());
    assertTrue(alert.evidence().contains("1000.01"));
    assertTrue(alert.evidence().contains("1000.00"));
    pipe("card-2", "tx-2", "1000.00", 1);
    assertTrue(output.isEmpty());
  }

  @Test
  void flagsTheCardTestingPattern() {
    pipe("card-3", "tx-1", "0.50", 2000);
    assertTrue(output.isEmpty());
    pipe("card-3", "tx-2", "750.00", 2540);
    FraudAlert alert = Codecs.decodeAlert(output.readKeyValue().value);
    assertEquals("pattern", alert.ruleId());
    assertTrue(alert.evidence().contains("0.50"));
    assertTrue(alert.evidence().contains("750.00"));
  }

  @Test
  void capsThePerCardHistoryAt100Entries() {
    for (int i = 0; i < 105; i++) {
      pipe("card-4", "tx-" + i, "1.00", 3000 + i);
    }
    assertFalse(output.isEmpty());
    KeyValueStore<String, String> store =
        driver.getKeyValueStore(FraudDetectionTopology.HISTORY_STORE);
    String raw = store.get("card-4");
    assertEquals(100, raw.split(";", -1).length);
  }
}
