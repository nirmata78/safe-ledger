package io.safeledger.wallet.client;

/**
 * Every wallet call returns one of four outcomes instead of throwing. The distinction between
 * {@link Ambiguous} and {@link Unavailable} is the whole point: an ambiguous call may have moved
 * money and must be resolved; an unavailable call certainly did not.
 */
public sealed interface WalletOutcome<T> {

  /** The wallet performed the operation (or idempotently replayed an earlier one). */
  record Success<T>(T value) implements WalletOutcome<T> {}

  /** The wallet answered and refused, e.g. INSUFFICIENT_FUNDS. Definitive; no money moved. */
  record Rejected<T>(String code, String detail) implements WalletOutcome<T> {}

  /**
   * The request may have reached the wallet but no answer arrived in time (read timeout, reset
   * after send). Money MAY have moved. Resolve by lookup on the client reference.
   */
  record Ambiguous<T>(String cause) implements WalletOutcome<T> {}

  /**
   * The request certainly did not take effect: connection refused, 503 before processing, breaker
   * open, bulkhead full, or deadline already spent before sending.
   */
  record Unavailable<T>(String cause) implements WalletOutcome<T> {}
}
