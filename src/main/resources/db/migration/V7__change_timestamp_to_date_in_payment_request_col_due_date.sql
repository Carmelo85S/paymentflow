ALTER TABLE payment_request
ALTER COLUMN due_date TYPE DATE
USING due_date::DATE;