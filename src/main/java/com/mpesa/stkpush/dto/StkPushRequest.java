package com.mpesa.stkpush.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StkPushRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.0", message = "Amount must be at least 1")
    private BigDecimal amount;

    @Pattern(regexp = "^\\+?254[17]\\d{8}$", message = "Invalid phone number format. Use +254XXXXXXXXX")
    private String phone;

    private Long savedNumberId;

    private String idempotencyKey;

    private String metadata;
}
