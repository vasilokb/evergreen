UPDATE saga_step
SET
    action_endpoint = '/api/v1.0/limit-service/rate',
    compensation_endpoint = '/api/v1.0/limit-service/rate'
WHERE
    action_endpoint = '/api/v1.0/limit-service/calculate-rate'
    OR compensation_endpoint = '/api/v1.0/limit-service/calculate-rate';