package io.github.trysac.hex_fraud_detection.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

/** Property tests of the invariants of the fraud rules. */
class RulesPropertiesTest {

  @Property
  void amountRuleFlagsExactlyAboveThreshold(@ForAll @LongRange(min = 1, max = 200000) long cents) {
    AmountRule rule = new AmountRule(new AmountThreshold(new BigDecimal("1000.00")));
    Transaction tx = new Transaction("tx-1", "card-1", BigDecimal.valueOf(cents, 2), Instant.EPOCH);
    assertEquals(cents > 100000L, rule.evaluate(tx, List.of()).isPresent());
  }

  @Property
  void velocityRuleFlagsExactlyAtLimit(@ForAll @IntRange(min = 0, max = 9) int priorCount) {
    VelocityRule rule = new VelocityRule(new RuleSettings(5, Duration.ofSeconds(60)));
    List<Transaction> history =
        IntStream.range(0, priorCount)
            .mapToObj(
                i ->
                    new Transaction(
                        "tx-" + i, "card-1", new BigDecimal("10.00"), Instant.ofEpochSecond(i)))
            .toList();
    Transaction current =
        new Transaction(
            "tx-current", "card-1", new BigDecimal("10.00"), Instant.ofEpochSecond(priorCount));
    assertEquals(priorCount >= 5, rule.evaluate(current, history).isPresent());
  }
}
