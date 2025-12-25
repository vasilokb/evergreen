--v1.0-insert-table-saga-step-limit-updating author: Grigorev Alex
-- Удаляем старое ограничение
ALTER TABLE saga_step
    DROP CONSTRAINT IF EXISTS saga_step_step_name_key;

-- Добавляем новое ограничение для уникальной пары
ALTER TABLE saga_step
    ADD CONSTRAINT saga_step_step_name_scenario_type_unique
        UNIQUE (step_name, scenario_type);
INSERT INTO saga_step
(id,
 step_name,
 scenario_type,
 step_order,
 service_name,
 action_endpoint,
 compensation_endpoint,
 expected_status,
 max_retries,
 retry_interval)
VALUES (gen_random_uuid(),
        'step_1',
        'LIMIT_UPDATING',
        '1',
        'MS LoanRequest',
        '/api/v1.0/loanrequest-service/subrequest',
        '/api/v1.0/loanrequest-service/subrequest',
        200,
        3,
        5),

       (gen_random_uuid(),
        'step_2',
        'LIMIT_UPDATING',
        '2',
        'MS Limit',
        '/api/v1.0/limit-service/calc-balance',
        '/api/v1.0/limit-service/calc-balance',
        200,
        3,
        5);

