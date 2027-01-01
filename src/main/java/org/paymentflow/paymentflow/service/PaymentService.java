package org.paymentflow.paymentflow.service;

import jakarta.persistence.EntityNotFoundException;
import org.paymentflow.paymentflow.model.Payment;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.PaymentRequestStatus;
import org.paymentflow.paymentflow.model.PaymentType;
import org.paymentflow.paymentflow.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentRequestService paymentRequestService;

    public PaymentService(PaymentRepository paymentRepository, PaymentRequestService paymentRequestService1) {
        this.paymentRepository = paymentRepository;
        this.paymentRequestService = paymentRequestService1;
    }

    @Transactional
    public Payment startPayment(Long paymentRequestId) {
        PaymentRequest pr = paymentRequestService.findById(paymentRequestId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payment request not found"));

        if (pr.getStatus() != PaymentRequestStatus.PENDING) {
            throw new IllegalStateException("Payment request is not pending");
        }

        Payment payment = new Payment(
                pr.getAmount(),
                PaymentType.PAYMENT,
                pr.getReceiver(),
                pr
        );
        payment.startProcessing();

        return paymentRepository.save(payment);
    }

    @Transactional
    public void completePayment(Long paymentId) {
        Payment p = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found"));

        p.complete();
        PaymentRequest pr = p.getPaymentRequest();
        pr.markAsPaid();
    }
}
