package org.paymentflow.paymentflow.service;

import java.time.LocalDate;
import java.util.Optional;

import org.paymentflow.paymentflow.form.PaymentRequestForm;
import org.paymentflow.paymentflow.model.PaymentRequestStatus;
import org.springframework.transaction.annotation.Transactional;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.PaymentRequestRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
            LocalDate dueDate) {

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
    public Optional<PaymentRequest> updatePaymentRequest(Long id, PaymentRequestForm form) {
        return paymentRequestRepository
                .findById(id)
                .map(pr -> {
                    copyRequestToPr(form, pr);
                    return paymentRequestRepository.save(pr);
                });
    }

    @Transactional
    public boolean delete(Long id) {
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

    @Transactional(readOnly = true)
    public List<PaymentRequest> getRequestsByUserId(Long userId) {
        return paymentRequestRepository.findByReceiverId(userId);
    }

    private void copyRequestToPr(
            PaymentRequestForm form,
            PaymentRequest paymentRequest) {

        User receiver = userService.findById(form.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        paymentRequest.setReceiver(receiver);
        paymentRequest.setDescription(form.getDescription());
        paymentRequest.setAmount(form.getAmount());
        paymentRequest.setDueDate(form.getDueDate());
    }

    public PaymentRequest.PaymentRequestStats calculateStats(List<PaymentRequest> pr) {
        long pending = pr.stream().filter(p -> p.getStatus() == PaymentRequestStatus.PENDING).count();
        BigDecimal sumPending = BigDecimal.ZERO;
        BigDecimal sumPaid = BigDecimal.ZERO;
        BigDecimal sumExpired = BigDecimal.ZERO;
        BigDecimal sumCancelled = BigDecimal.ZERO;

        for (PaymentRequest p : pr) {

            switch (p.getStatus()) {
                case PENDING -> sumPending = sumPending.add(p.getAmount());
                case PAID -> sumPaid = sumPaid.add(p.getAmount());
                case EXPIRED -> sumExpired = sumExpired.add(p.getAmount());
                case CANCELLED -> sumCancelled = sumCancelled.add(p.getAmount());
            }
        }

        return new PaymentRequest.PaymentRequestStats(
                pending, sumPending, sumPaid, sumExpired, sumCancelled
        );
    }

    @Transactional(readOnly = true)
    public Optional<PaymentRequest> getPaymentRequestWithReceiver(Long id) {
        return paymentRequestRepository.findByIdWithReceiver(id);
    }

    @Transactional
    public void expireRequest() {
        List<PaymentRequest> overDue =
                paymentRequestRepository
                        .findByStatusAndDueDateLessThanEqual(
                                PaymentRequestStatus.PENDING,
                                LocalDate.now()
                        );

        for (PaymentRequest pr : overDue) {
            pr.markAsExpired();
        }
    }

    @Transactional
    public void cancelRequest(Long id) {
        PaymentRequest pr =
                paymentRequestRepository.findById(id).orElseThrow(() -> new IllegalArgumentException(
                        "Payment request not found"
                ));
        pr.cancel();
    }

    @Transactional(readOnly = true)
    public Optional<PaymentRequest> findById(Long id) {
        return paymentRequestRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequest> findByReceiverIdWithUsers(Long id) {
        return paymentRequestRepository.findByReceiverIdWithUsers(id);
    }
}


