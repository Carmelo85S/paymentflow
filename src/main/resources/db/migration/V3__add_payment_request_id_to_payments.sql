ALTER TABLE payments
ADD COLUMN payments_request_id BIGINT;

ALTER TABLE payments
ADD CONSTRAINT fk_payments_payment_request
FOREIGN KEY (payments_request_id)
REFERENCES payment_request(id);