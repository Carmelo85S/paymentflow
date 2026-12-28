package org.paymentflow.paymentflow.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_request")
public class PaymentRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "description", length = 255, nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentRequestStatus status;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected PaymentRequest() {
    }

    public PaymentRequest(User createdBy, User receiver, BigDecimal amount, String description, LocalDate dueDate) {
        if (createdBy == null) {
            throw new IllegalArgumentException(" Created by can not be null");
        }

        this.createdBy = createdBy;
        setReceiver(receiver);
        setAmount(amount);
        setDescription(description);
        this.status = PaymentRequestStatus.PENDING;
        setDueDate(dueDate);
    }

    public Long getId() {
        return id;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        if (receiver == null) {
            throw new IllegalArgumentException(" Receiver can not be null");
        }
        this.receiver = receiver;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        if (status != null && status != PaymentRequestStatus.PENDING && status != PaymentRequestStatus.EXPIRED) {
            throw new IllegalStateException(
                    "Cannot modify amount after payment request processing has started"
            );
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }

        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(" Descriptios can not be empty.");
        }

        if (description.length() > 255) {
            throw new IllegalArgumentException(" Description can not exceed 255 characters.");
        }
        this.description = description;
    }

    public PaymentRequestStatus getStatus() {
        return status;
    }


    public void markAsPaid() {
        if (status != PaymentRequestStatus.PENDING) {
            throw new IllegalStateException(" Request is not pending.");
        }
        this.status = PaymentRequestStatus.PAID;
    }

    public void markAsExpired() {
        if (status != PaymentRequestStatus.PENDING) {
            throw new IllegalStateException(" Only pending request can expire.");
        }

        if (LocalDate.now().isBefore(dueDate)) {
            throw new IllegalStateException(" Payment request has not reached its due date");
        }

        this.status = PaymentRequestStatus.EXPIRED;

    }

    public void cancel() {
        if (status != PaymentRequestStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be cancelled"
            );
        }

        this.status = PaymentRequestStatus.CANCELLED;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new IllegalArgumentException(" Due date can not be null");
        }

        if (!dueDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    " Due date must be in the future."
            );
        }

        if (status != PaymentRequestStatus.PENDING
                && status != PaymentRequestStatus.EXPIRED) {
            throw new IllegalStateException(
                    "Cannot modify due date for a processed payment request"
            );
        }
        this.dueDate = dueDate;

        if (status == PaymentRequestStatus.EXPIRED) {
            this.status = PaymentRequestStatus.PENDING;
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public record PaymentRequestStats(
            long pending,
            BigDecimal sumPending,
            BigDecimal sumPaid,
            BigDecimal sumExpired,
            BigDecimal sumCancelled
    ) {
    }

}
