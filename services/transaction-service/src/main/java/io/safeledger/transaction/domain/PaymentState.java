package io.safeledger.transaction.domain;

/**
 * Internal payment lifecycle. Richer than the API's {@code PaymentStatus}; see the state diagram in
 * docs/architecture.md. {@link #UNKNOWN} is the only ambiguous state and it is always bounded: at
 * decision time it becomes {@link #REVERSAL_PENDING} (the till is told DECLINED, retryable).
 */
public enum PaymentState {
  /** Intent persisted, wallet not yet answered. */
  PENDING(ExternalStatus.NONE),
  /** Phase 1 terminal success: wallet debit posted. */
  DEBITED(ExternalStatus.APPROVED),
  /** Phase 2: funds reserved, capture not yet confirmed. */
  HELD(ExternalStatus.APPROVED),
  /** Phase 2: capture issued, awaiting confirmation. */
  CAPTURING(ExternalStatus.APPROVED),
  /** Phase 2 terminal success: money moved. */
  CAPTURED(ExternalStatus.APPROVED),
  /** Wallet call outcome not known (timeout after send). Resolved by lookup on reference. */
  UNKNOWN(ExternalStatus.NONE),
  /** Terminal. Wallet refused, or wallet unavailable, or reversed before authorisation. */
  DECLINED(ExternalStatus.DECLINED),
  /** Money may have moved and must be returned: compensating credit (P1) or release (P2). */
  REVERSAL_PENDING(ExternalStatus.REVERSAL_PENDING),
  /** Terminal. Any money that moved has been returned. */
  REVERSED(ExternalStatus.REVERSED);

  /** Mirrors api/transaction-service/v1 PaymentStatus; NONE means "not yet decided". */
  public enum ExternalStatus {
    NONE,
    APPROVED,
    DECLINED,
    REVERSAL_PENDING,
    REVERSED
  }

  private final ExternalStatus externalStatus;

  PaymentState(ExternalStatus externalStatus) {
    this.externalStatus = externalStatus;
  }

  public ExternalStatus externalStatus() {
    return externalStatus;
  }
}
