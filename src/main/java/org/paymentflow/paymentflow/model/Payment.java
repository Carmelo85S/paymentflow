package org.paymentflow.paymentflow.model;

import java.math.BigDecimal;

public class Payment {
    private Long id;
    private BigDecimal amount;
    private PaymentType type;
    private PaymentStatus status;

    protected Payment(){}

    public Payment(BigDecimal amount, PaymentType type){
        setAmount(amount);
        setType(type);
        this.status = PaymentStatus.PENDING;
    }

    public Long getId() {
        return id;
    }


    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(" Amount must be greater than zero");
        }
        this.amount = amount;
    }

    public PaymentType getType() {
        return type;
    }

    public void setType(PaymentType type) {
        if(type == null){
            throw new IllegalArgumentException(" Payment type can not be null.");
        }
        this.type = type;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void startProcessing() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment cannot be processed"
            );
        }

        this.status = PaymentStatus.PROCESSING;
    }

    public void complete() {
        if (status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Payment cannot be completed"
            );
        }

        this.status = PaymentStatus.COMPLETED;
    }

    public void fail() {
        if (status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Payment cannot fail from this state"
            );
        }

        this.status = PaymentStatus.FAILED;
    }

}
