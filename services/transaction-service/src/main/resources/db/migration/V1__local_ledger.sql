-- Transaction Service local ledger. Wallet Service is external and unmodifiable, so every
-- consistency question (what did we promise, what may have moved, what is still open) must be
-- answerable from here without the wallet being reachable.
--
-- Money is always bigint minor units + ISO-4217 currency. Never numeric/float.

-- Inbound idempotency. INSERT-first: the primary-key violation IS the duplicate detection.
-- Never SELECT-then-INSERT (that is the same check-then-act race, one layer down).
CREATE TABLE idempotency_key (
    scope               varchar(16)  NOT NULL CHECK (scope IN ('PAYMENT', 'REVERSAL')),
    idem_key            varchar(64)  NOT NULL,
    request_fingerprint char(64)     NOT NULL,          -- sha256(canonical body); mismatch => 422
    state               varchar(16)  NOT NULL CHECK (state IN ('IN_FLIGHT', 'COMPLETE')),
    response_status     smallint,
    response_body       jsonb,
    created_at          timestamptz  NOT NULL DEFAULT now(),
    expires_at          timestamptz  NOT NULL,           -- > every retrier's max window (24 h default)
    PRIMARY KEY (scope, idem_key)
);
CREATE INDEX ix_idempotency_key_expiry ON idempotency_key (expires_at);

CREATE TABLE payment (
    payment_id        uuid         PRIMARY KEY,          -- also the wallet `reference`
    idempotency_key   varchar(64)  NOT NULL UNIQUE,
    account_no        varchar(20)  NOT NULL,
    amount_minor      bigint       NOT NULL CHECK (amount_minor > 0),
    currency          char(3)      NOT NULL,
    terminal_id       varchar(32)  NOT NULL,
    merchant_id       varchar(32)  NOT NULL,
    narration         varchar(140),
    decision_mode     varchar(16)  NOT NULL CHECK (decision_mode IN ('DIRECT_DEBIT', 'HOLD_CAPTURE', 'STAND_IN')),
    state             varchar(20)  NOT NULL,
    decline_reason    varchar(40),
    wallet_debit_id   varchar(64),                       -- P1 (and P2 after capture)
    wallet_hold_id    varchar(64),                       -- P2
    hold_expires_at   timestamptz,                       -- P2, copied from the WALLET's clock
    deadline_at       timestamptz  NOT NULL,
    created_at        timestamptz  NOT NULL DEFAULT now(),
    decided_at        timestamptz,
    updated_at        timestamptz  NOT NULL DEFAULT now(),
    version           integer      NOT NULL DEFAULT 0    -- optimistic concurrency between workers
);
CREATE INDEX ix_payment_account_created ON payment (account_no, created_at);
-- Reaper / reconciler query: proportional to OPEN work, not to history.
CREATE INDEX ix_payment_open ON payment (state, updated_at)
    WHERE state IN ('PENDING', 'UNKNOWN', 'HELD', 'CAPTURING', 'REVERSAL_PENDING');

-- Reversal is addressed by the ORIGINAL idempotency key: a till that timed out never learned the
-- paymentId. payment_id is NULL for a tombstone (reversal arrived before the original).
CREATE TABLE reversal (
    reversal_id               uuid         PRIMARY KEY,
    original_idempotency_key  varchar(64)  NOT NULL UNIQUE,
    payment_id                uuid         REFERENCES payment (payment_id),
    reason                    varchar(24)  NOT NULL,
    state                     varchar(20)  NOT NULL CHECK (state IN ('ACCEPTED', 'AWAITING_ORIGINAL', 'COMPLETED', 'NOT_REQUIRED')),
    wallet_credit_id          varchar(64),
    created_at                timestamptz  NOT NULL DEFAULT now(),
    completed_at              timestamptz
);

-- DB-backed work queue (ADR-0004). Claimed with FOR UPDATE SKIP LOCKED; bounded attempts with
-- exponential backoff + full jitter; DEAD rows alert and are replayed by an operator.
CREATE TABLE work_item (
    work_item_id     bigserial    PRIMARY KEY,
    kind             varchar(20)  NOT NULL CHECK (kind IN ('RESOLVE_UNKNOWN', 'REVERSE', 'CAPTURE', 'RELEASE')),
    payment_id       uuid         NOT NULL REFERENCES payment (payment_id),
    state            varchar(12)  NOT NULL DEFAULT 'PENDING' CHECK (state IN ('PENDING', 'CLAIMED', 'DONE', 'DEAD')),
    attempts         smallint     NOT NULL DEFAULT 0,
    next_attempt_at  timestamptz  NOT NULL DEFAULT now(),
    claimed_by       varchar(64),
    claimed_at       timestamptz,
    last_error       text,
    created_at       timestamptz  NOT NULL DEFAULT now(),
    UNIQUE (kind, payment_id)     -- enqueue is idempotent: one job per action per payment
);
CREATE INDEX ix_work_item_claimable ON work_item (next_attempt_at) WHERE state = 'PENDING';
CREATE INDEX ix_work_item_stuck ON work_item (claimed_at) WHERE state = 'CLAIMED';

-- Transactional outbox: written in the SAME transaction as the state change it describes.
-- A relay (deferred, see roadmap) publishes it; until then it is the audit trail.
CREATE TABLE outbox (
    outbox_id     bigserial    PRIMARY KEY,
    aggregate_id  uuid         NOT NULL,
    event_type    varchar(48)  NOT NULL,
    payload       jsonb        NOT NULL,
    occurred_at   timestamptz  NOT NULL DEFAULT now(),
    published_at  timestamptz
);
CREATE INDEX ix_outbox_unpublished ON outbox (outbox_id) WHERE published_at IS NULL;
