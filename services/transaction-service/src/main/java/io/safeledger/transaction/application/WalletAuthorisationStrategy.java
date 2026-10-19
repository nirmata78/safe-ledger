package io.safeledger.transaction.application;

import io.safeledger.transaction.domain.DecisionMode;
import io.safeledger.wallet.client.Deadline;
import java.util.UUID;

/**
 * Port between the authorisation use case and the wallet. One adapter per {@link DecisionMode}:
 *
 * <ul>
 *   <li>{@code DirectDebitStrategy} (M1-T3) — Phase 1, wallet v1 {@code POST /debits}
 *   <li>{@code HoldCaptureStrategy} (M3-T1) — Phase 2, wallet v2 {@code POST /holds}
 * </ul>
 *
 * <p>{@link #decide} runs on the till's critical path inside the deadline. {@link #complete} and
 * {@link #reverse} run from the work queue, never on the request thread.
 */
public interface WalletAuthorisationStrategy {

  DecisionMode mode();

  /** Make the money decision. Must return before {@code deadline}; never queues. */
  Decision decide(PaymentCommand payment, Deadline deadline);

  /** Post-decision follow-up: no-op for DIRECT_DEBIT, capture for HOLD_CAPTURE. Idempotent. */
  void complete(UUID paymentId);

  /** Return money that may have moved: compensating credit or release. Idempotent. */
  void reverse(UUID paymentId);

  record PaymentCommand(
      UUID paymentId, String accountNo, long amountMinor, String currency, String narration) {}

  sealed interface Decision {
    record Approved(String walletRef) implements Decision {}

    record Declined(String reason, boolean retryable) implements Decision {}

    /** Outcome unknown at the deadline: caller declines retryably and enqueues a reversal. */
    record Unresolved(String cause) implements Decision {}
  }
}
