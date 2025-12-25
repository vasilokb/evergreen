--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/credit_history.sql runInTransaction=false

CREATE TABLE credit_history
(
    id              UUID
        CONSTRAINT pk_credit_history_id PRIMARY KEY,
    client_id       UUID           NOT NULL
        CONSTRAINT fk_credit_history_client_id REFERENCES client (id),
    total_loans     INTEGER        NOT NULL,
    early_repayment DECIMAL(20, 2) NOT NULL,
    overdue_debt    DECIMAL(20, 2) NOT NULL
);

CREATE INDEX idx_credit_history_client_id ON credit_history (client_id);

--rollback DROP TABLE IF EXISTS credit_history CASCADE;