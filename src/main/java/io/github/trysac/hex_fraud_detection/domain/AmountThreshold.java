package io.github.trysac.hex_fraud_detection.domain;

import java.math.BigDecimal;

/**
 * The amount threshold of {@link AmountRule}. A value object: a non-positive threshold is rejected.
 *
 * @param value the threshold, strictly positive
 */
public record AmountThreshold(BigDecimal value) {

  /** Compact constructor enforcing the invariant of the threshold. */
  public AmountThreshold {
    if (value == null || value.signum() <= 0) {
      throw new IllegalArgumentException("threshold must be positive");
    }
  }
}
