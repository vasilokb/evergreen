--liquibase formatted sql

--changeset Zinakov Sergey:v0.1-3-autofill-test-data-2025-04-16

INSERT INTO cur_acc
    (cur_acc_id, bank_name, bik, kpp, swift_code)
VALUES ('40702810700035964668',
        'ПАО EverGreen',
        '044525225',
        '773601001',
        'EVGRRUMS'),

       ('40702810700035964669',
        'ПАО EverGreen',
        '044525226',
        '773601002',
        'EVGRRUMS2')
;

INSERT INTO deal_limit
(limit_id, approved_amount, approved_rate, approved_term_months, remaining_amount)
VALUES ('19f3ee06-96f1-4c9c-993c-3ca3bf0907d5',
        10000000.00,
        21.00,
        24,
        5000000.00),

       ('19f3ee06-96f1-4c9c-993c-3ca3bf0907d6',
        50000000.00,
        20.00,
        36,
        25000000.00)
;

INSERT INTO deal_request
(sub_request_id, main_request_id, taken_amount, purpose,
 name_client, inn_client, form_ownership, ogrn_client, okved_client)
VALUES (1110000010003,
        111000001000,
        10000000.00,
        'BUSINESS_EXPANSION',
        'ООО ''ИТехнологии''',
        '1234567890',
        'OOO',
        '1234567890123',
        '62.01'),

       (1110000010004,
        111000001000,
        20000000.00,
        'BUSINESS_EXPANSION',
        'ООО ''ИТехнологии''',
        '1234567890',
        'OOO',
        '1234567890123',
        '62.01'),

       (1110000010005,
        111000001000,
        20000000.00,
        'BUSINESS_EXPANSION',
        'ООО ''ИТехнологии''',
        '1234567890',
        'OOO',
        '1234567890123',
        '62.01')
;


INSERT INTO loan_deal
(deal_id, sub_request_id, limit_id, cur_acc_id, credit_number, create_date, close_date,
 term_tranche, repay_tranche, status, manager_id, agreement, agreement_status, comment, cur_account_id)
VALUES ('412e8401-e29b-41d4-a716-347645440001',
        1110000010003,
        '19f3ee06-96f1-4c9c-993c-3ca3bf0907d5',
        '40702810700035964668',
        'EVG-0101-0001-001',
        '2025-10-19 12:34:56',
        '2026-08-19 10:23:54',
        12,
        'Аннуитетный платеж',
        'UNDER_APPROVAL',
        '550e8400-e29b-41d4-a716-446655440012',
        true,
        'NOT_AGREED',
        'Отказано по причине банкротства клиента',
        '550e8400-e29b-41d4-a716-446655440012'),

       ('412e8401-e29b-41d4-a716-347645440002',
        1110000010004,
        '19f3ee06-96f1-4c9c-993c-3ca3bf0907d6',
        '40702810700035964669',
        'EVG-0101-0001-002',
        '2025-11-19 12:34:56',
        '2026-09-19 10:23:54',
        24,
        'Платеж',
        'ISSUED',
        '550e8400-e29b-41d4-a716-446655440012',
        false,
        null,
        'Отказано по причине банкротства клиента',
        '650e8400-e29b-41d4-a716-446655440012'),

       ('d153e353-2a32-4763-b930-b27fbc980da5',
        1110000010005,
        '19f3ee06-96f1-4c9c-993c-3ca3bf0907d6',
        '40702810700035964668',
        'EVG-0101-0001-004',
        '2025-11-19 13:34:56',
        '2026-09-19 14:23:54',
        24,
        'Платеж',
        'CLOSED',
        'd153e353-2a32-4763-b930-b27fbc980da5',
        false,
        null,
        'Отказано по причине банкротства клиента',
        'd153e353-2a32-4763-b930-b27fbc980da5');
