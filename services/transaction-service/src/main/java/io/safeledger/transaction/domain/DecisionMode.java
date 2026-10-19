package io.safeledger.transaction.domain;

/**
 * The wallet mechanism that decides a payment. Chosen once at intake and persisted, so a payment
 * always finishes (capture, reversal, reconciliation) with the mechanism it started with — that is
 * what makes the Phase 1 → Phase 2 cutover safe to roll forward and back (ADR-0005).
 */
public enum DecisionMode {
  /**
   * Phase 1: the funds-checked wallet debit IS the authorisation. Reversal = compensating credit.
   */
  DIRECT_DEBIT,
  /** Phase 2: atomic hold decides; capture is asynchronous. Reversal = release. */
  HOLD_CAPTURE,
  /** Breaker open + stand-in policy enabled + under floor limit. Disabled by default (ADR-0002). */
  STAND_IN
}
