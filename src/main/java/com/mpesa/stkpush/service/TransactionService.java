package com.mpesa.stkpush.service;

import com.mpesa.stkpush.dto.TransactionResponse;
import com.mpesa.stkpush.entity.MpesaTransaction;
import com.mpesa.stkpush.repository.MpesaTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final MpesaTransactionRepository transactionRepository;

    public Page<TransactionResponse> searchTransactions(
            MpesaTransaction.TransactionStatus status,
            String phone,
            Long orderId,
            Pageable pageable) {

        return transactionRepository.searchTransactions(status, phone, orderId, pageable)
                .map(this::mapToResponse);
    }

    public TransactionResponse getTransactionByTxnId(String txnId) {
        MpesaTransaction transaction = transactionRepository.findByTxnId(txnId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        return mapToResponse(transaction);
    }

    public TransactionResponse getTransactionById(Long id) {
        MpesaTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        return mapToResponse(transaction);
    }

    private TransactionResponse mapToResponse(MpesaTransaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .txnId(transaction.getTxnId())
                .merchantRequestId(transaction.getMerchantRequestId())
                .checkoutRequestId(transaction.getCheckoutRequestId())
                .orderId(transaction.getOrder() != null ? transaction.getOrder().getId() : null)
                .orderNumber(transaction.getOrder() != null ? transaction.getOrder().getOrderNumber() : null)
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .phone(transaction.getPhone())
                .status(transaction.getStatus().name())
                .mpesaReceiptNumber(transaction.getMpesaReceiptNumber())
                .requestTimestamp(transaction.getRequestTimestamp())
                .callbackTimestamp(transaction.getCallbackTimestamp())
                .callbackPayload(transaction.getCallbackPayload())
                .initiationMethod(transaction.getInitiationMethod())
                .failureReason(transaction.getFailureReason())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
