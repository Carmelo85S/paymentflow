package org.paymentflow.paymentflow.service;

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

    public PaymentRequestService(PaymentRequestRepository paymentRequestRepository,UserService userService) {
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

        if(admin.getRole() != UserRole.ADMIN){
            throw new IllegalStateException(
                    " Only administrator can create payment request."
            );
        }

        if(receiver.getRole() != UserRole.USER){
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

    @Transactional(readOnly = true)
    public List<PaymentRequest> getAllPaymentsRequest(){
        return paymentRequestRepository.findAll();
    }

    @Transactional(readOnly = true)
    public PaymentRequest getPaymentRequestById(Long id){
        return paymentRequestRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(" Payment request not found"));
    }

}
