package com.mpesa.stkpush.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "mpesa_transactions", indexes = {
    @Index(name = "idx_mpesa_txn_id", columnList = "txn_id"),
    @Index(name = "idx_mpesa_order", columnList = "order_id"),
    @Index(name = "idx_mpesa_status", columnList = "status"),
    @Index(name = "idx_mpesa_phone", columnList = "phone"),
    @Index(name = "idx_mpesa_receipt", columnList = "mpesa_receipt_number"),
    @Index(name = "idx_mpesa_request_timestamp", columnList = "request_timestamp")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MpesaTransaction extends BaseEntity {

    @Column(name = "txn_id", nullable = false, unique = true, length = 100)
    private String txnId; // Internal transaction ID

    @Column(name = "merchant_request_id", length = 100)
    private String merchantRequestId; // From M-Pesa

    @Column(name = "checkout_request_id", length = 100)
    private String checkoutRequestId; // From M-Pesa

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "KES";

    @Column(nullable = false, length = 20)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "saved_number_id")
    private SavedNumber savedNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiated_by")
    private User initiatedBy;

    @Column(name = "initiation_method", length = 50)
    private String initiationMethod; // manual, saved_number, recurring

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TransactionStatus status = TransactionStatus.CREATED;

    @Column(name = "mpesa_receipt_number", length = 50)
    private String mpesaReceiptNumber;

    @Column(name = "request_timestamp")
    private LocalDateTime requestTimestamp;

    @Column(name = "callback_timestamp")
    private LocalDateTime callbackTimestamp;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "callback_payload", columnDefinition = "jsonb")
    private Map<String, Object> callbackPayload;

    @Column(name = "idempotency_key", length = 100)
    private String idempotencyKey;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "client_ip", length = 50)
    private String clientIp;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    public enum TransactionStatus {
        CREATED, PENDING, SUCCESS, FAILED, EXPIRED, CANCELLED
    }
}
