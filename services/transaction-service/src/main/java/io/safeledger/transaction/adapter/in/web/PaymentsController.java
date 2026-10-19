package io.safeledger.transaction.adapter.in.web;

import io.safeledger.transaction.v1.api.PaymentsApi;
import io.safeledger.transaction.v1.api.ReversalsApi;
import io.safeledger.transaction.v1.model.Payment;
import io.safeledger.transaction.v1.model.PaymentRequest;
import io.safeledger.transaction.v1.model.Reversal;
import io.safeledger.transaction.v1.model.ReversalRequest;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implements the generated contract (api/transaction-service/v1). Contract first: change the YAML,
 * regenerate, then let the compiler show what to change here.
 */
@RestController
@RequestMapping("/v1")
class PaymentsController implements PaymentsApi, ReversalsApi {

  @Override
  public ResponseEntity<Payment> createPayment(
      String idempotencyKey, PaymentRequest paymentRequest, Integer requestDeadlineMs) {
    // TODO(M1-T1, M1-T3): idempotency gate → persist intent → strategy.decide() → respond.
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @Override
  public ResponseEntity<Payment> getPayment(UUID paymentId) {
    // TODO(M1-T4)
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @Override
  public ResponseEntity<Reversal> createReversal(
      String idempotencyKey, ReversalRequest reversalRequest) {
    // TODO(M1-T4): tombstone / queue / no-op / compensate, by original state.
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }
}
