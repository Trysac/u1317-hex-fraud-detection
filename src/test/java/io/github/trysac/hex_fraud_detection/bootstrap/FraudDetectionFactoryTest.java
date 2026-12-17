package io.github.trysac.hex_fraud_detection.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_fraud_detection.domain.AmountRule;
import io.github.trysac.hex_fraud_detection.domain.FraudRule;
import io.github.trysac.hex_fraud_detection.domain.PatternRule;
import io.github.trysac.hex_fraud_detection.domain.VelocityRule;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the bootstrap wiring. */
class FraudDetectionFactoryTest {

  @Test
  void providesTheDefaultRulesInOrder() {
    List<FraudRule> rules = FraudDetectionFactory.defaultRules();
    assertEquals(
        List.of(VelocityRule.RULE_ID, AmountRule.RULE_ID, PatternRule.RULE_ID),
        rules.stream().map(FraudRule::id).toList());
  }

  @Test
  void wiresTheUseCaseAndTheTopology() {
    FraudDetectionFactory.fraudDetector(alert -> {}, Clock.systemUTC());
    assertNotNull(
        FraudDetectionFactory.topology(
            FraudDetectionFactory.fraudDetector(alert -> {}, Clock.systemUTC())));
  }

  @Test
  void rejectsANullUseCase() {
    assertThrows(NullPointerException.class, () -> FraudDetectionFactory.topology(null));
  }
}
