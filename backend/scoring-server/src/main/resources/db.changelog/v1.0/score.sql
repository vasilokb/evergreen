--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/score.sql runInTransaction=false

CREATE TABLE score
(
    id               UUID
        CONSTRAINT pk_score_id PRIMARY KEY,
    client_id        UUID           NOT NULL
        CONSTRAINT fk_score_client_id REFERENCES client (id),
    account_history  DECIMAL(20, 2) NOT NULL,
    credit_history   DECIMAL(20, 2) NOT NULL,
    financial_report DECIMAL(20, 2) NOT NULL,
    cb_history       DECIMAL(20, 2) NOT NULL,
    score_point      INTEGER        NOT NULL,
    score_date       TIMESTAMP      NOT NULL
);

CREATE INDEX idx_score_client_id ON score (client_id);
CREATE INDEX idx_score_score_date ON score (score_date);
CREATE INDEX idx_score_score_point ON score (score_point);

--rollback DROP TABLE IF EXISTS score CASCADE;