package io.github.trysac.hex_fraud_detection.domain;

import java.time.Duration;

/**
 * Settings of a windowed rule. A value object: a non-positive limit or window is rejected.
 *
 * @param limit the maximum number of transactions allowed inside the window, strictly positive
 * @param window the length of the window, strictly positive
 */
public record RuleSettings(int limit, Duration window) {

  /** Compact constructor enforcing the invariants of the settings. */
  public RuleSettings {
    if (limit <= 0) {
      throw new IllegalArgumentException("limit must be positive");
    }
    if (window == null || window.isZero() || window.isNegative()) {
      throw new IllegalArgumentException("window must be positive");
    }
  }
}
