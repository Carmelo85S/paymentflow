ALTER TABLE payments
RENAME COLUMN payments_request_id TO payment_request_id;

ALTER TABLE payments
ALTER COLUMN payment_request_id SET NOT NULL;