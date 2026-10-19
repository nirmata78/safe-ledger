package io.safeledger.transaction.application;

import io.safeledger.transaction.config.SafeLedgerProperties;
import io.safeledger.transaction.domain.DecisionMode;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;
import org.springframework.stereotype.Component;

/**
 * Chooses the decision mode for a NEW payment (ADR-0005). Accounts are bucketed 0–99 by a stable
 * hash, so an account stays in one mode as the percentage ramps 0 → 1 → 10 → 50 → 100, and the kill
 * switch returns every new payment to DIRECT_DEBIT instantly. In-flight payments are not affected:
 * their mode is persisted.
 */
@Component
public class DecisionModeRouter {

  private final SafeLedgerProperties.Rollout rollout;

  public DecisionModeRouter(SafeLedgerProperties properties) {
    this.rollout = properties.rollout();
  }

  public DecisionMode modeFor(String accountNo) {
    if (rollout.killSwitch() || rollout.holdCapturePercent() <= 0) {
      return DecisionMode.DIRECT_DEBIT;
    }
    return bucketOf(accountNo) < rollout.holdCapturePercent()
        ? DecisionMode.HOLD_CAPTURE
        : DecisionMode.DIRECT_DEBIT;
  }

  static int bucketOf(String accountNo) {
    CRC32 crc = new CRC32();
    crc.update(accountNo.getBytes(StandardCharsets.UTF_8));
    return (int) (crc.getValue() % 100);
  }
}
