package org.paymentflow.paymentflow.service;

import java.util.Optional;

import org.paymentflow.paymentflow.dto.PaymentRequestRq;
import org.springframework.transaction.annotation.Transactional;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.PaymentRequestRepository;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentRequestService {
    private final PaymentRequestRepository paymentRequestRepository;
    private final UserService userService;

    public PaymentRequestService(PaymentRequestRepository paymentRequestRepository, UserService userService) {
        this.paymentRequestRepository = paymentRequestRepository;
        this.userService = userService;
    }

    @Transactional
    public PaymentRequest createPaymentRequest(
            Long adminId,
            Long receiverId,
            BigDecimal amount,
            String description,
            LocalDateTime dueDate) {

        User admin = userService.findById(adminId)
                .orElseThrow(() ->
                        new IllegalArgumentException(" Admin not found"));

        User receiver = userService.findById(receiverId)
                .orElseThrow(() ->
                        new IllegalArgumentException(" Receiver not found"));

        if (admin.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException(
                    " Only administrator can create payment request."
            );
        }

        if (receiver.getRole() != UserRole.USER) {
            throw new IllegalStateException(
                    " Payment request receiver must be a regular user"
            );
        }

        PaymentRequest paymentRequest = new PaymentRequest(
                admin,
                receiver,
                amount,
                description,
                dueDate
        );

        return paymentRequestRepository.save(paymentRequest);
    }

    @Transactional
    public Optional<PaymentRequest> updatePaymentRequest(Long id, PaymentRequestRq form) {
        return paymentRequestRepository.findById(id).map(pr -> {
            copyRequestToPr(form, pr);
            return paymentRequestRepository.save(pr);
        });
    }

    @Transactional
    public boolean delete(Long id){
        return paymentRequestRepository.findById(id).map(pr -> {
            paymentRequestRepository.delete(pr);
            return true;
        }).orElse(false);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequest> getAllPaymentsRequest() {
        return paymentRequestRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<PaymentRequest> getPaymentRequestById(Long id) {
        return paymentRequestRepository.findById(id);
    }

    private void copyRequestToPr(
            PaymentRequestRq form,
            PaymentRequest paymentRequest) {

        User receiver = userService.findById(form.receiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        paymentRequest.setReceiver(receiver);
        paymentRequest.setDescription(form.description());
        paymentRequest.setAmount(form.amount());
    }
}


