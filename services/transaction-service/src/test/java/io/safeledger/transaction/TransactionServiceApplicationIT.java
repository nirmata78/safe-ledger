package io.safeledger.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Skeleton smoke test: the service boots on a real Postgres, migrations apply, contract is served.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Testcontainers(disabledWithoutDocker = true)
class TransactionServiceApplicationIT {

  @Container @ServiceConnection
  static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

  @Autowired RestTestClient client;
  @Autowired JdbcTemplate jdbc;

  @Test
  void migrationsCreateTheLocalLedger() {
    Integer tables =
        jdbc.queryForObject(
            "select count(*) from information_schema.tables where table_name in"
                + " ('idempotency_key','payment','reversal','work_item','outbox')",
            Integer.class);

    assertThat(tables).isEqualTo(5);
  }

  @Test
  void contractIsServedButNotYetImplemented() {
    client
        .post()
        .uri("/v1/payments")
        .header("Idempotency-Key", "skeleton-0001")
        .header("Content-Type", "application/json")
        .body(
            """
            {"accountNo":"ACC-OK-0001","amount":{"minorUnits":1000,"currency":"NGN"},
             "terminalId":"T1","merchantId":"M1"}
            """)
        .exchange()
        .expectStatus()
        .isEqualTo(HttpStatus.NOT_IMPLEMENTED);
  }
}
