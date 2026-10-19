package io.safeledger.wallet.client;

import io.safeledger.wallet.v1.model.Balances;
import io.safeledger.wallet.v1.model.Credit;
import io.safeledger.wallet.v1.model.CreditRequest;
import io.safeledger.wallet.v1.model.Debit;
import io.safeledger.wallet.v1.model.DebitRequest;
import java.util.Optional;

/**
 * The EXISTING wallet API (api/wallet-service/v1). Phase 1 decides payments with {@link
 * #postDebit}: the debit is atomic and funds-checked at the wallet, so there is no check-then-act
 * race even though other systems debit the same accounts.
 *
 * <p>TODO(M1-T2): implement with Spring RestClient (JDK HttpClient, per-call timeout from {@link
 * Deadline#capAt}), mapping DUPLICATE_REFERENCE to {@link WalletOutcome.Success} of the original
 * debit.
 */
public interface WalletV1Client {

  /** Informational only. Never used to make a debit decision (see ADR-0001). */
  WalletOutcome<Balances> getBalances(String accountNo, Deadline deadline);

  WalletOutcome<Debit> postDebit(String accountNo, DebitRequest request, Deadline deadline);

  WalletOutcome<Optional<Debit>> findDebitByReference(
      String accountNo, String reference, Deadline deadline);

  WalletOutcome<Credit> postCredit(String accountNo, CreditRequest request, Deadline deadline);
}
