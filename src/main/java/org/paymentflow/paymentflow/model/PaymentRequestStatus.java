package org.paymentflow.paymentflow.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

public enum PaymentRequestStatus {
    PENDING,
    PAID,
    EXPIRED,
    CANCELLED

}