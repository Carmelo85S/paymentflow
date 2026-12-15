package org.paymentflow.paymentflow.dto;

import org.paymentflow.paymentflow.model.PaymentRequest;

import java.math.BigDecimal;

public record PaymentRequestRs(Long id, Long receiverId, String description, BigDecimal amount) {

    public static PaymentRequestRs from(PaymentRequest paymentRequest) {
        return new PaymentRequestRs(
                paymentRequest.getId(),
                paymentRequest.getReceiver().getId(),
                paymentRequest.getDescription(),
                paymentRequest.getAmount()
        );
    }
}
