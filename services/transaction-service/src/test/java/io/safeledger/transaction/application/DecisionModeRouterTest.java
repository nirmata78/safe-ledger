package io.safeledger.transaction.application;

import static org.assertj.core.api.Assertions.assertThat;

import io.safeledger.transaction.config.SafeLedgerProperties;
import io.safeledger.transaction.config.SafeLedgerProperties.Budget;
import io.safeledger.transaction.config.SafeLedgerProperties.Rollout;
import io.safeledger.transaction.config.SafeLedgerProperties.StandIn;
import io.safeledger.transaction.domain.DecisionMode;
import java.time.Duration;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class DecisionModeRouterTest {

  @Test
  void zeroPercentRoutesEverythingToDirectDebit() {
    DecisionModeRouter router = routerWith(0, false);

    assertThat(router.modeFor("ACC-OK-0001")).isEqualTo(DecisionMode.DIRECT_DEBIT);
  }

  @Test
  void hundredPercentRoutesEverythingToHoldCapture() {
    DecisionModeRouter router = routerWith(100, false);

    assertThat(accounts().map(router::modeFor)).containsOnly(DecisionMode.HOLD_CAPTURE);
  }

  @Test
  void killSwitchOverridesRollout() {
    DecisionModeRouter router = routerWith(100, true);

    assertThat(accounts().map(router::modeFor)).containsOnly(DecisionMode.DIRECT_DEBIT);
  }

  @Test
  void rampingUpNeverMovesAnAccountBackToDirectDebit() {
    DecisionModeRouter tenPercent = routerWith(10, false);
    DecisionModeRouter fiftyPercent = routerWith(50, false);

    accounts()
        .filter(a -> tenPercent.modeFor(a) == DecisionMode.HOLD_CAPTURE)
        .forEach(a -> assertThat(fiftyPercent.modeFor(a)).isEqualTo(DecisionMode.HOLD_CAPTURE));
  }

  private static java.util.stream.Stream<String> accounts() {
    return IntStream.range(0, 1_000).mapToObj(i -> "ACC-%06d".formatted(i));
  }

  private static DecisionModeRouter routerWith(int percent, boolean killSwitch) {
    return new DecisionModeRouter(
        new SafeLedgerProperties(
            new Budget(
                Duration.ofMillis(2400),
                Duration.ofMillis(800),
                Duration.ofMillis(300),
                Duration.ofSeconds(2)),
            new Rollout(percent, killSwitch),
            new StandIn(false, 0, 0, 0)));
  }
}
