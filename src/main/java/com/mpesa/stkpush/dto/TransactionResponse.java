package com.mpesa.stkpush.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class TransactionResponse {
    private Long id;
    private String txnId;
    private String merchantRequestId;
    private String checkoutRequestId;
    private Long orderId;
    private String orderNumber;
    private BigDecimal amount;
    private String currency;
    private String phone;
    private String status;
    private String mpesaReceiptNumber;
    private LocalDateTime requestTimestamp;
    private LocalDateTime callbackTimestamp;
    private Map<String, Object> callbackPayload;
    private String initiationMethod;
    private String failureReason;
    private LocalDateTime createdAt;
}
