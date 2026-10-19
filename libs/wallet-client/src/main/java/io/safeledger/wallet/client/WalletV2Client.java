package io.safeledger.wallet.client;

import io.safeledger.wallet.v2.model.CaptureRequest;
import io.safeledger.wallet.v2.model.Hold;
import io.safeledger.wallet.v2.model.HoldRequest;
import java.util.Optional;

/**
 * The PROPOSED holds extension (api/wallet-service/v2). Used by Phase 2 once the Wallet team ships
 * it. Idempotency keys are derived deterministically from the paymentId so they survive restarts.
 *
 * <p>TODO(M3-T1): implement.
 */
public interface WalletV2Client {

  WalletOutcome<Hold> placeHold(
      String accountNo, HoldRequest request, String idempotencyKey, Deadline deadline);

  WalletOutcome<Optional<Hold>> findHoldByReference(
      String accountNo, String reference, Deadline deadline);

  WalletOutcome<Hold> getHold(String holdId, Deadline deadline);

  WalletOutcome<Hold> captureHold(
      String holdId, CaptureRequest request, String idempotencyKey, Deadline deadline);

  WalletOutcome<Hold> releaseHold(String holdId, String idempotencyKey, Deadline deadline);
}
