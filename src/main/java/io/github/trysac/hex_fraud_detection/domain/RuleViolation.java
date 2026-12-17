package io.github.trysac.hex_fraud_detection.domain;

/**
 * The violation a rule detected for one transaction: the rule id and the evidence backing it.
 *
 * @param ruleId the identifier of the rule that flagged the transaction
 * @param evidence a human-readable proof, at most 200 characters
 */
public record RuleViolation(String ruleId, String evidence) {

  private static final int MAX_EVIDENCE_LENGTH = 200;

  /** Compact constructor enforcing the invariants of a violation. */
  public RuleViolation {
    if (ruleId == null || ruleId.isBlank()) {
      throw new IllegalArgumentException("ruleId must not be blank");
    }
    if (evidence == null || evidence.isBlank()) {
      throw new IllegalArgumentException("evidence must not be blank");
    }
    if (evidence.length() > MAX_EVIDENCE_LENGTH) {
      throw new IllegalArgumentException("evidence must not exceed 200 characters");
    }
  }
}
