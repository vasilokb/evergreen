--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/financial_report.sql runInTransaction=false

CREATE TABLE financial_report
(
    id            UUID
        CONSTRAINT pk_financial_report_id PRIMARY KEY,
    client_id     UUID           NOT NULL
        CONSTRAINT fk_financial_report_client_id REFERENCES client (id),
    liquidity     DECIMAL(20, 4) NOT NULL,
    autonomy      DECIMAL(20, 4) NOT NULL,
    profitability DECIMAL(20, 4) NOT NULL,
    turnover      DECIMAL(20, 4) NOT NULL
);

CREATE INDEX idx_financial_report_client_id ON financial_report (client_id);

--rollback DROP TABLE IF EXISTS financial_report CASCADE;