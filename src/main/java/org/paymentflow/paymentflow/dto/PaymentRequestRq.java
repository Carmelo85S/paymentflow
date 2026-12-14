package org.paymentflow.paymentflow.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequestRq(

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description cannot exceed 255 characters")
        String description,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be at least 0.01 SEK")
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        @NotNull(message = "Recipient is required")
        Long receiverId

) {
}