-- HelvetiaGuard – Initial Schema
-- Flyway owns DDL; spring.jpa.hibernate.ddl-auto=validate

CREATE TABLE users (
    id           BIGSERIAL PRIMARY KEY,
    email        VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role         VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'ANALYST')),
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE customers (
    id                 BIGSERIAL PRIMARY KEY,
    external_reference VARCHAR(100) NOT NULL UNIQUE,
    full_name          VARCHAR(255) NOT NULL,
    country            VARCHAR(3)   NOT NULL,
    risk_profile       VARCHAR(20)  NOT NULL CHECK (risk_profile IN ('LOW', 'MEDIUM', 'HIGH')),
    created_at         TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_customer_country ON customers (country);

CREATE TABLE accounts (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT       NOT NULL REFERENCES customers (id),
    iban_like_reference VARCHAR(34)  NOT NULL UNIQUE,
    currency            VARCHAR(3)   NOT NULL CHECK (currency IN ('CHF', 'EUR', 'USD', 'GBP')),
    balance             NUMERIC(19,4) NOT NULL DEFAULT 0,
    status              VARCHAR(20)  NOT NULL CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_account_customer_id ON accounts (customer_id);

CREATE TABLE financial_transactions (
    id                  BIGSERIAL PRIMARY KEY,
    account_id          BIGINT        NOT NULL REFERENCES accounts (id),
    type                VARCHAR(20)   NOT NULL CHECK (type IN ('INCOMING', 'OUTGOING')),
    amount              NUMERIC(19,4) NOT NULL,
    currency            VARCHAR(3)    NOT NULL CHECK (currency IN ('CHF', 'EUR', 'USD', 'GBP')),
    destination_country VARCHAR(3),
    counterparty_name   VARCHAR(255),
    channel             VARCHAR(20)   NOT NULL CHECK (channel IN ('CARD', 'TRANSFER', 'CASH', 'ONLINE')),
    description         VARCHAR(500),
    occurred_at         TIMESTAMP     NOT NULL,
    created_at          TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transaction_account_id  ON financial_transactions (account_id);
CREATE INDEX idx_transaction_occurred_at ON financial_transactions (occurred_at);

CREATE TABLE risk_assessments (
    id             BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT       NOT NULL REFERENCES financial_transactions (id),
    score          NUMERIC(5,2) NOT NULL,
    level          VARCHAR(20)  NOT NULL CHECK (level IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    explanations   TEXT         NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_risk_score ON risk_assessments (score);

CREATE TABLE alerts (
    id                  BIGSERIAL PRIMARY KEY,
    transaction_id      BIGINT       NOT NULL REFERENCES financial_transactions (id),
    risk_assessment_id  BIGINT       NOT NULL REFERENCES risk_assessments (id),
    status              VARCHAR(30)  NOT NULL CHECK (status IN ('OPEN', 'IN_REVIEW', 'ESCALATED', 'CLOSED', 'FALSE_POSITIVE')),
    reason              VARCHAR(500),
    assigned_to         VARCHAR(255),
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_alert_status     ON alerts (status);
CREATE INDEX idx_alert_created_at ON alerts (created_at);

CREATE TABLE audit_logs (
    id             BIGSERIAL PRIMARY KEY,
    actor_email    VARCHAR(255) NOT NULL,
    action         VARCHAR(100) NOT NULL,
    entity_type    VARCHAR(100) NOT NULL,
    entity_id      VARCHAR(100) NOT NULL,
    previous_value TEXT,
    new_value      TEXT,
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW()
);
