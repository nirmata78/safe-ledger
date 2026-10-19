package io.safeledger.wallet.client;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * An absolute point in time by which a caller needs an answer. Passed down every hop instead of
 * independently configured timeouts, so a downstream call can never outlive its caller (see
 * docs/architecture.md, "Deadline budget").
 */
public record Deadline(Instant expiresAt, Clock clock) {

  public static Deadline in(Duration budget, Clock clock) {
    return new Deadline(clock.instant().plus(budget), clock);
  }

  /** Time left, never negative. */
  public Duration remaining() {
    Duration left = Duration.between(clock.instant(), expiresAt);
    return left.isNegative() ? Duration.ZERO : left;
  }

  /** The timeout to use for one call: the smaller of the call's own limit and what is left. */
  public Duration capAt(Duration perCallLimit) {
    Duration left = remaining();
    return left.compareTo(perCallLimit) < 0 ? left : perCallLimit;
  }

  public boolean isExpired() {
    return remaining().isZero();
  }
}
