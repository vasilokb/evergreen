--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/cb_history.sql runInTransaction=false

CREATE TABLE cb_history
(
    id                UUID
        CONSTRAINT pk_cb_history_id PRIMARY KEY,
    client_id         UUID           NOT NULL
        CONSTRAINT fk_cb_history_client_id REFERENCES client (id),
    open_loans        INTEGER        NOT NULL,
    total_debt        DECIMAL(20, 2) NOT NULL,
    overdue           BOOLEAN        NOT NULL,
    average_loan_term TIMESTAMP      NOT NULL,
    debt_income_ratio DECIMAL(20, 4) NOT NULL
);

CREATE INDEX idx_cb_history_client_id ON cb_history (client_id);
CREATE INDEX idx_cb_history_overdue ON cb_history (overdue);

--rollback DROP TABLE IF EXISTS cb_history CASCADE;