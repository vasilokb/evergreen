--liquibase formatted sql
--changeset Bukhun_Andrey:EVERGREEN-1994.1 logicalFilePath=db.changelog/v1.0/client.sql runInTransaction=false

CREATE TABLE client
(
    id            UUID
        CONSTRAINT pk_client_id PRIMARY KEY,
    inn           VARCHAR(12)  NOT NULL
        CONSTRAINT uq_client_inn UNIQUE
        CONSTRAINT ch_client_inn CHECK (LENGTH(inn) IN (10, 12)),
    ogrn          VARCHAR(15)  NOT NULL
        CONSTRAINT uq_client_ogrn UNIQUE
        CONSTRAINT ch_client_ogrn CHECK (LENGTH(ogrn) IN (13, 15)),
    address_legal VARCHAR(255) NOT NULL,
    start_date    TIMESTAMP    NOT NULL,
    updated_at    TIMESTAMP    NOT NULL,
    end_date      TIMESTAMP    NOT NULL,
    is_active     BOOLEAN      NOT NULL
);

CREATE INDEX idx_client_inn ON client (inn);
CREATE INDEX idx_client_ogrn ON client (ogrn);
CREATE INDEX idx_client_dates ON client (start_date, end_date);
CREATE INDEX idx_client_is_active ON client (is_active);

--rollback DROP TABLE IF EXISTS client CASCADE;