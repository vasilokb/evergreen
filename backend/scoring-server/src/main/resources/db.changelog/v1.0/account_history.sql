--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/account_history.sql runInTransaction=false

CREATE TABLE account_history
(
    id               UUID
        CONSTRAINT pk_account_history_id PRIMARY KEY,
    client_id        UUID           NOT NULL
        CONSTRAINT fk_account_history_client_id REFERENCES client (id),
    opening_date     TIMESTAMP      NOT NULL,
    closing_date     TIMESTAMP      NOT NULL,
    currency         VARCHAR(255)   NOT NULL,
    cur_acc_id       VARCHAR(255)   NOT NULL,
    balance_average  DECIMAL(20, 2) NOT NULL,
    cash_flow_ratio  DECIMAL(5, 4)  NOT NULL,
    turnover_average DECIMAL(20, 2) NOT NULL
);

CREATE INDEX idx_account_history_client_id ON account_history (client_id);
CREATE INDEX idx_account_history_cur_acc_id ON account_history (cur_acc_id);
CREATE INDEX idx_account_history_dates ON account_history (opening_date, closing_date);

--rollback DROP TABLE IF EXISTS account_history CASCADE;