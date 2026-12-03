package org.paymentflow.paymentflow.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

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

    public User getUser() {
        return user;
    }

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id", nullable = false)
    private PaymentRequest paymentRequest;

    protected Payment(){}

    public Payment(BigDecimal amount, PaymentType type, User user, PaymentRequest paymentRequest){
        this.paymentId = UUID.randomUUID().toString();
        setUser(user);
        setPaymentRequest(paymentRequest);
        setAmount(paymentRequest.getAmount());
        setType(type);
        this.status = PaymentStatus.PENDING;
    }


    public Long getId() {
        return id;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public PaymentRequest getPaymentRequest() {
        return paymentRequest;
    }

    public void setPaymentRequest(PaymentRequest paymentRequest) {
        if(paymentRequest == null){
            throw new IllegalArgumentException(" Payment request can not be null");
        }

        if(user != null && !user.getId().equals(paymentRequest.getReceiver().getId())){
            throw new IllegalArgumentException(" Payment user must match payment request receiver");
        }

        this.paymentRequest = paymentRequest;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setUser(User user) {
        if(user == null){
            throw new IllegalArgumentException("User cannot be null");
        }
        this.user = user;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
