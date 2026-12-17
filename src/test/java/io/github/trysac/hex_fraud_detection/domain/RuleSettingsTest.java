package io.github.trysac.hex_fraud_detection.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Tests of the rule settings value object. */
class RuleSettingsTest {

  @Test
  void acceptsPositiveLimitAndWindow() {
    RuleSettings settings = new RuleSettings(5, Duration.ofSeconds(60));
    assertEquals(5, settings.limit());
    assertEquals(Duration.ofSeconds(60), settings.window());
  }

  @Test
  void rejectsNonPositiveLimit() {
    IllegalArgumentException zero =
        assertThrows(
            IllegalArgumentException.class, () -> new RuleSettings(0, Duration.ofSeconds(60)));
    assertEquals("limit must be positive", zero.getMessage());
    IllegalArgumentException negative =
        assertThrows(
            IllegalArgumentException.class, () -> new RuleSettings(-1, Duration.ofSeconds(60)));
    assertEquals("limit must be positive", negative.getMessage());
  }

  @Test
  void rejectsNonPositiveWindow() {
    IllegalArgumentException zero =
        assertThrows(IllegalArgumentException.class, () -> new RuleSettings(5, Duration.ZERO));
    assertEquals("window must be positive", zero.getMessage());
    IllegalArgumentException negative =
        assertThrows(
            IllegalArgumentException.class, () -> new RuleSettings(5, Duration.ofSeconds(-1)));
    assertEquals("window must be positive", negative.getMessage());
    assertThrows(IllegalArgumentException.class, () -> new RuleSettings(5, null));
  }
}
