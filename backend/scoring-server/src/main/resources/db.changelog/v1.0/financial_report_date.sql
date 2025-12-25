--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/financial_report_date.sql runInTransaction=false

CREATE TABLE financial_report_date
(
    id                  UUID
        CONSTRAINT pk_financial_report_date_id PRIMARY KEY,
    financial_report_id UUID           NOT NULL
        CONSTRAINT fk_financial_report_date_financial_report_id REFERENCES financial_report (id),
    current_assets      DECIMAL(20, 2) NOT NULL,
    current_liabilities DECIMAL(20, 2) NOT NULL,
    equity              DECIMAL(20, 2) NOT NULL,
    balance_currency    DECIMAL(20, 2) NOT NULL,
    profit              DECIMAL(20, 2) NOT NULL,
    average_value       DECIMAL(20, 2) NOT NULL,
    revenue             DECIMAL(20, 2) NOT NULL
);

CREATE INDEX idx_financial_report_date_financial_report_id ON financial_report_date (financial_report_id);

--rollback DROP TABLE IF EXISTS financial_report_date CASCADE;