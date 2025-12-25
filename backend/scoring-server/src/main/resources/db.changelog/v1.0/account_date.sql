--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/account_date.sql runInTransaction=false

CREATE TABLE account_date
(
    id                 UUID
        CONSTRAINT pk_account_date_id PRIMARY KEY,
    account_history_id UUID           NOT NULL
        CONSTRAINT fk_account_date_account_history_id REFERENCES account_history (id),
    balance_end_day    DECIMAL(20, 2) NOT NULL,
    incoming_amount    DECIMAL(20, 2) NOT NULL,
    expense_amount     DECIMAL(20, 2) NOT NULL,
    count_day_receipt  INTEGER        NOT NULL
);

CREATE INDEX idx_account_date_account_history_id ON account_date (account_history_id);

--rollback DROP TABLE IF EXISTS account_date CASCADE;