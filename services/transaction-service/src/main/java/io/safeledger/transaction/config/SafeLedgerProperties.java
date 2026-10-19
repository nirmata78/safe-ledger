package io.safeledger.transaction.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * All tunables in one place. Values in application.yml are illustrative exercise assumptions
 * (docs/architecture.md, "Deadline budget"); tune them against the wallet's measured p99.9.
 */
@ConfigurationProperties("safeledger")
public record SafeLedgerProperties(
    @DefaultValue Budget budget, @DefaultValue Rollout rollout, @DefaultValue StandIn standIn) {

  /** Deadline budget, allocated top-down from the till's ~3 s patience. */
  public record Budget(
      @DefaultValue("2400ms") Duration serverTotal,
      @DefaultValue("800ms") Duration walletDecisionCall,
      @DefaultValue("300ms") Duration walletLookupCall,
      @DefaultValue("2s") Duration walletAsyncCall) {}

  /** Phase 1 → Phase 2 cutover (ADR-0005). */
  public record Rollout(
      @DefaultValue("0") int holdCapturePercent, @DefaultValue("false") boolean killSwitch) {}

  /** Floor-limit stand-in (ADR-0002). Built, tested, OFF until the business enables it. */
  public record StandIn(
      @DefaultValue("false") boolean enabled,
      @DefaultValue("0") long floorLimitMinor,
      @DefaultValue("0") long perAccountExposureCapMinor,
      @DefaultValue("0") long globalExposureCapMinor) {}
}
