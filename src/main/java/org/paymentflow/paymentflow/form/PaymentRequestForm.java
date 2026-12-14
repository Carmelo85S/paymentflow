package org.paymentflow.paymentflow.form;

import jakarta.validation.constraints.*;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentRequestForm {
    @NotNull(message="Select a recipient")
    private Long receiverId;

    @NotNull(message="Amount is required")
    @DecimalMin(value="0.01", message = "Amount must be at least 0.01 SEK")
    @Digits(integer = 10, fraction = 2, message = "Invalid amount format (max 2 decimals")
    private BigDecimal amount;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description can not exceed 255 characters")
    private String description;

    @NotNull(message = "Due date is required")
    @Future(message = "Due date must be in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dueDate;

    public PaymentRequestForm(){}

    public static PaymentRequestForm from(PaymentRequest pr) {
        PaymentRequestForm form = new PaymentRequestForm();

        form.setDescription(pr.getDescription());
        form.setAmount(pr.getAmount());
        form.setReceiverId(pr.getReceiver().getId());
        form.setDueDate(pr.getDueDate());

        return form;
    }
    public void setReceiverId(Long receiverId) {this.receiverId = receiverId;}
    public void setAmount(BigDecimal amount) {this.amount = amount;}
    public void setDescription(String description) {this.description = description;}
    public void setDueDate(LocalDateTime dueDate) {this.dueDate = dueDate;}

    public Long getReceiverId() {return receiverId;}
    public BigDecimal getAmount() {return amount;}
    public String getDescription() {return description;}
    public LocalDateTime getDueDate() {return dueDate;}


}
