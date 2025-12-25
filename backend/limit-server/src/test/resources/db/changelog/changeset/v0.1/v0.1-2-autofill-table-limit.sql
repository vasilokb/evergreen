--liquibase formatted sql

--changeset Zinakov Sergey:v0.1-2-autofill-table-limit-2025-05-06

INSERT INTO loan_limit
(id, loan_request_id, approved_amount, approved_term_months, approved_rate,
 remaining_amount, decision_valid_until, manager_id, decision_date, decision_status)
VALUES ('19f3ee06-96f1-4c9c-993c-3ca3bf0907d5',
        '84f3ee04-96f1-4c9c-993c-3ca3bf0907d1',
        1000000,
        12,
        20,
        1000000,
        '2030-11-01 13:00:00',
        '54f3ee04-96f1-4c9c-993c-3ca3bf0907d7',
        '2025-01-01 13:00:00',
        'REJECTED'),

       ('19f3ee06-96f1-4c9c-993c-3ca3bf0907d6',
        '84f3ee04-96f1-4c9c-993c-3ca3bf0907d2',
        5000000,
        60,
        15,
        5000000,
        '2030-11-01 13:00:00',
        '54f3ee04-96f1-4c9c-993c-3ca3bf0907d7',
        '2025-01-01 13:00:00',
        'PRE_APPROVED'),

       ('19f3ee06-96f1-4c9c-993c-3ca3bf0907d7',
        '84f3ee04-96f1-4c9c-993c-3ca3bf0907d3',
        100000000,
        120,
        10,
        100000000,
        '2030-11-01 13:00:00',
        '54f3ee04-96f1-4c9c-993c-3ca3bf0907d7',
        '2025-01-01 13:00:00',
        'APPROVED');