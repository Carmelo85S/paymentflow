package org.paymentflow.paymentflow.repository;

import org.paymentflow.paymentflow.model.PaymentRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {
}
