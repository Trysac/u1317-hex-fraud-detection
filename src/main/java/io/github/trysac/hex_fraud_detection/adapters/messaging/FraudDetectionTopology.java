package io.github.trysac.hex_fraud_detection.adapters.messaging;

import io.github.trysac.hex_fraud_detection.application.port.inbound.EvaluateTransactionUseCase;
import io.github.trysac.hex_fraud_detection.domain.FraudAlert;
import io.github.trysac.hex_fraud_detection.domain.Transaction;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.processor.api.Processor;
import org.apache.kafka.streams.processor.api.ProcessorContext;
import org.apache.kafka.streams.processor.api.Record;
import org.apache.kafka.streams.state.KeyValueStore;
import org.apache.kafka.streams.state.StoreBuilder;
import org.apache.kafka.streams.state.Stores;

/**
 * Builds the Kafka Streams topology of the fraud detection service. It reads the {@code
 * transactions} topic, keeps a bounded per-card history in a state store and writes one {@code
 * FraudAlert} per flagged transaction to the {@code fraud-alerts} topic. The history is
 * order-insensitive, so an event arriving out of order inside the grace window is still detected.
 */
public final class FraudDetectionTopology {

  /** The topic the topology reads. */
  public static final String TRANSACTIONS_TOPIC = "transactions";

  /** The topic the topology writes fraud alerts to. */
  public static final String ALERTS_TOPIC = "fraud-alerts";

  /** The name of the per-card history state store. */
  public static final String HISTORY_STORE = "card-history";

  private static final Duration HISTORY_RETENTION = Duration.ofMinutes(10);
  private static final int MAX_HISTORY_ENTRIES = 100;
  private static final String HISTORY_SEPARATOR = ";";

  private FraudDetectionTopology() {}

  /**
   * Builds the topology.
   *
   * @param useCase the inbound port the topology drives
   * @return the topology reading {@value #TRANSACTIONS_TOPIC} and writing {@value #ALERTS_TOPIC}
   */
  public static Topology build(EvaluateTransactionUseCase useCase) {
    Objects.requireNonNull(useCase, "useCase");
    StoreBuilder<KeyValueStore<String, String>> historyStore =
        Stores.keyValueStoreBuilder(
            Stores.inMemoryKeyValueStore(HISTORY_STORE), Serdes.String(), Serdes.String());
    Topology topology = new Topology();
    topology.addSource(
        "transactions-source",
        Serdes.String().deserializer(),
        Serdes.String().deserializer(),
        TRANSACTIONS_TOPIC);
    topology.addProcessor(
        "fraud-detector", () -> new FraudProcessor(useCase), "transactions-source");
    topology.addStateStore(historyStore, "fraud-detector");
    topology.addSink(
        "fraud-alerts-sink",
        ALERTS_TOPIC,
        Serdes.String().serializer(),
        Serdes.String().serializer(),
        "fraud-detector");
    return topology;
  }

  private static final class FraudProcessor implements Processor<String, String, String, String> {

    private final EvaluateTransactionUseCase useCase;
    private ProcessorContext<String, String> context;
    private KeyValueStore<String, String> historyStore;

    FraudProcessor(EvaluateTransactionUseCase useCase) {
      this.useCase = Objects.requireNonNull(useCase, "useCase");
    }

    @Override
    public void init(ProcessorContext<String, String> context) {
      this.context = context;
      this.historyStore = context.getStateStore(HISTORY_STORE);
    }

    @Override
    public void process(Record<String, String> record) {
      Transaction current = Codecs.decodeTransaction(record.value());
      List<Transaction> history = readHistory(current);
      for (FraudAlert alert : useCase.evaluate(current, history)) {
        context.forward(
            new Record<>(
                alert.cardId(), Codecs.encodeAlert(alert), alert.detectedAt().toEpochMilli()));
      }
      appendHistory(current);
    }

    private List<Transaction> readHistory(Transaction current) {
      String raw = historyStore.get(current.cardId());
      if (raw == null || raw.isEmpty()) {
        return List.of();
      }
      long cutoff = current.timestamp().toEpochMilli() - HISTORY_RETENTION.toMillis();
      List<Transaction> history = new ArrayList<>();
      for (String part : raw.split(HISTORY_SEPARATOR, -1)) {
        if (part.isEmpty()) {
          continue;
        }
        Transaction prior = Codecs.decodeTransaction(part);
        if (prior.timestamp().toEpochMilli() >= cutoff) {
          history.add(prior);
        }
      }
      return List.copyOf(history);
    }

    private void appendHistory(Transaction current) {
      String raw = historyStore.get(current.cardId());
      List<String> encoded = new ArrayList<>();
      if (raw != null && !raw.isEmpty()) {
        encoded.addAll(Arrays.asList(raw.split(HISTORY_SEPARATOR, -1)));
      }
      encoded.add(Codecs.encodeTransaction(current));
      long cutoff = current.timestamp().toEpochMilli() - HISTORY_RETENTION.toMillis();
      encoded.removeIf(part -> Codecs.decodeTransaction(part).timestamp().toEpochMilli() < cutoff);
      while (encoded.size() > MAX_HISTORY_ENTRIES) {
        encoded.remove(0);
      }
      historyStore.put(current.cardId(), String.join(HISTORY_SEPARATOR, encoded));
    }
  }
}
