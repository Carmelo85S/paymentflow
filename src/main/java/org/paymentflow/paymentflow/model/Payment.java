package org.paymentflow.paymentflow.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_id", nullable = false, unique = true)
    private String paymentId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private PaymentType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private PaymentStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Payment(){}

    public Payment(BigDecimal amount, PaymentType type){
        this.paymentId = UUID.randomUUID().toString();
        setAmount(amount);
        setType(type);
        this.status = PaymentStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        if (status != null && status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Cannot modify amount after processing has started"
            );
        }

        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(" Amount must be greater than zero");
        }
        this.amount = amount;
    }

    public PaymentType getType() {
        return type;
    }

    public void setType(PaymentType type) {
        if (status != null && status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Cannot modify payment type after processing has started"
            );
        }

        if (type == null) {
            throw new IllegalArgumentException("Payment type cannot be null");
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
