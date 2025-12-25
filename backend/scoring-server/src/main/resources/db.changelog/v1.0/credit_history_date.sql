--liquibase formatted sql
--changeset Engel_Sergey:EVERGREEN-4036 logicalFilePath=db.changelog/v1.0/credit_history_date_v2.sql

DROP TABLE IF EXISTS credit_history_date CASCADE;

CREATE TABLE credit_history_date
(
    id                 UUID
        CONSTRAINT pk_credit_history_date_id PRIMARY KEY,
    credit_history_id  UUID           NOT NULL
        CONSTRAINT fk_credit_history_date_credit_history_id REFERENCES credit_history (id),
    credit_number      VARCHAR(255)   NOT NULL,
    loan_term          INTEGER        NOT NULL,
    real_loan_term     INTEGER        NOT NULL,
    overdue_amount     DECIMAL(20, 2),
    total_debt         DECIMAL(20, 2),
    CONSTRAINT uq_credit_history_date_credit_number UNIQUE (credit_number)
);

CREATE INDEX idx_credit_history_date_credit_history_id ON credit_history_date (credit_history_id);

--rollback DROP TABLE IF EXISTS credit_history_date CASCADE;