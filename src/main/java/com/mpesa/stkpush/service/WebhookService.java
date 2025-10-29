package com.mpesa.stkpush.service;

import com.mpesa.stkpush.dto.MpesaCallbackRequest;
import com.mpesa.stkpush.entity.MpesaTransaction;
import com.mpesa.stkpush.entity.Order;
import com.mpesa.stkpush.repository.MpesaTransactionRepository;
import com.mpesa.stkpush.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final MpesaTransactionRepository transactionRepository;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    @Transactional
    public void handleMpesaCallback(MpesaCallbackRequest callback) {
        log.info("Processing M-Pesa callback");

        try {
            MpesaCallbackRequest.StkCallback stkCallback = callback.getBody().getStkCallback();

            // Find transaction
            MpesaTransaction transaction = transactionRepository
                    .findByCheckoutRequestId(stkCallback.getCheckoutRequestID())
                    .orElseThrow(() -> new RuntimeException("Transaction not found for CheckoutRequestID: " +
                            stkCallback.getCheckoutRequestID()));

            // Prevent duplicate processing
            if (transaction.getStatus() == MpesaTransaction.TransactionStatus.SUCCESS ||
                transaction.getStatus() == MpesaTransaction.TransactionStatus.FAILED) {
                log.warn("Transaction already processed: {}", transaction.getTxnId());
                return;
            }

            // Process result
            boolean isSuccess = stkCallback.getResultCode() == 0;
            transaction.setCallbackTimestamp(LocalDateTime.now());

            if (isSuccess) {
                processSuccessfulPayment(transaction, stkCallback);
            } else {
                processFailedPayment(transaction, stkCallback);
            }

            // Save callback payload
            Map<String, Object> callbackPayload = new HashMap<>();
            callbackPayload.put("MerchantRequestID", stkCallback.getMerchantRequestID());
            callbackPayload.put("CheckoutRequestID", stkCallback.getCheckoutRequestID());
            callbackPayload.put("ResultCode", stkCallback.getResultCode());
            callbackPayload.put("ResultDesc", stkCallback.getResultDesc());
            transaction.setCallbackPayload(callbackPayload);

            transactionRepository.save(transaction);

            // Send notification
            notificationService.notifyTransactionUpdate(transaction);

            log.info("Callback processed successfully for transaction: {}", transaction.getTxnId());

        } catch (Exception e) {
            log.error("Error processing M-Pesa callback", e);
            throw new RuntimeException("Failed to process callback: " + e.getMessage(), e);
        }
    }

    private void processSuccessfulPayment(MpesaTransaction transaction,
                                         MpesaCallbackRequest.StkCallback stkCallback) {
        log.info("Processing successful payment for transaction: {}", transaction.getTxnId());

        transaction.setStatus(MpesaTransaction.TransactionStatus.SUCCESS);

        // Extract metadata
        if (stkCallback.getCallbackMetadata() != null &&
            stkCallback.getCallbackMetadata().getItem() != null) {

            for (MpesaCallbackRequest.Item item : stkCallback.getCallbackMetadata().getItem()) {
                if ("MpesaReceiptNumber".equals(item.getName())) {
                    transaction.setMpesaReceiptNumber(item.getValue().toString());
                }
            }
        }

        // Update order status
        if (transaction.getOrder() != null) {
            Order order = transaction.getOrder();
            order.setStatus(Order.OrderStatus.PAID);
            orderRepository.save(order);
            log.info("Order marked as PAID: {}", order.getOrderNumber());
        }
    }

    private void processFailedPayment(MpesaTransaction transaction,
                                     MpesaCallbackRequest.StkCallback stkCallback) {
        log.info("Processing failed payment for transaction: {}", transaction.getTxnId());

        transaction.setStatus(MpesaTransaction.TransactionStatus.FAILED);
        transaction.setFailureReason(stkCallback.getResultDesc());
    }
}
