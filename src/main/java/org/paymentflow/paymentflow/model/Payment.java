package org.paymentflow.paymentflow.model;

import java.math.BigDecimal;

public class Payment {
    private Long id;
    private BigDecimal amount;
    private PaymentType type;
    private PaymentStatus status;

    protected Payment(){};

    protected Payment(BigDecimal amount, PaymentType type, PaymentStatus status){
        this.amount = amount;
        this.type = type;
        this.status = status;
    }
}
