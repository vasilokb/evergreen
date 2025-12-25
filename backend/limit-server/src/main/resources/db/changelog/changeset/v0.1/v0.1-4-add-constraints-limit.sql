-- замена невалидных значений
UPDATE public.loan_limit
SET approved_rate = 0
WHERE approved_rate < 0;

UPDATE public.loan_limit
SET approved_amount = 0
WHERE approved_amount < 0;

UPDATE public.loan_limit
SET remaining_amount = 0
WHERE remaining_amount < 0;

UPDATE public.loan_limit
SET decision_valid_until = decision_date + INTERVAL '1 day'
WHERE decision_valid_until < decision_date;

-- добавление ограничений
ALTER TABLE public.loan_limit
    ADD CONSTRAINT approved_amount CHECK ( approved_amount >= 0),
    ADD CONSTRAINT approved_rate CHECK ( approved_rate >= 0 ),
    ADD CONSTRAINT remaining_amount CHECK ( remaining_amount >= 0 ),
    ADD CONSTRAINT decision_valid_until CHECK ( decision_valid_until >= decision_date );