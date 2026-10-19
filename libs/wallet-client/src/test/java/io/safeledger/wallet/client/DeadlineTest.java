package io.safeledger.wallet.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class DeadlineTest {

  private final Clock clock = Clock.fixed(Instant.parse("2026-10-19T10:00:00Z"), ZoneOffset.UTC);

  @Test
  void perCallTimeoutIsCappedByRemainingBudget() {
    Deadline deadline = Deadline.in(Duration.ofMillis(300), clock);

    assertThat(deadline.capAt(Duration.ofMillis(800))).isEqualTo(Duration.ofMillis(300));
    assertThat(deadline.capAt(Duration.ofMillis(100))).isEqualTo(Duration.ofMillis(100));
  }

  @Test
  void spentDeadlineReportsZeroNotNegative() {
    Deadline deadline = new Deadline(clock.instant().minusSeconds(1), clock);

    assertThat(deadline.remaining()).isEqualTo(Duration.ZERO);
    assertThat(deadline.isExpired()).isTrue();
  }
}
