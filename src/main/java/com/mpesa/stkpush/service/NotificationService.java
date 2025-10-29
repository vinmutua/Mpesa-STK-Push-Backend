package com.mpesa.stkpush.service;

import com.mpesa.stkpush.entity.MpesaTransaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyTransactionUpdate(MpesaTransaction transaction) {
        try {
            log.info("Sending transaction update notification for: {}", transaction.getTxnId());

            // Send to user-specific topic
            if (transaction.getInitiatedBy() != null) {
                messagingTemplate.convertAndSendToUser(
                        transaction.getInitiatedBy().getId().toString(),
                        "/queue/transactions",
                        buildNotificationPayload(transaction)
                );
            }

            // Also send to admin topic
            messagingTemplate.convertAndSend(
                    "/topic/transactions",
                    buildNotificationPayload(transaction)
            );

        } catch (Exception e) {
            log.error("Error sending notification", e);
        }
    }

    private Object buildNotificationPayload(MpesaTransaction transaction) {
        return new TransactionNotification(
                transaction.getTxnId(),
                transaction.getStatus().name(),
                transaction.getMpesaReceiptNumber(),
                transaction.getAmount(),
                transaction.getPhone()
        );
    }

    private record TransactionNotification(
            String txnId,
            String status,
            String receiptNumber,
            java.math.BigDecimal amount,
            String phone
    ) {}
}
