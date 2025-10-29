package com.mpesa.stkpush.service;

import com.mpesa.stkpush.dto.*;
import com.mpesa.stkpush.entity.*;
import com.mpesa.stkpush.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final MpesaTransactionRepository transactionRepository;
    private final OrderRepository orderRepository;
    private final SavedNumberRepository savedNumberRepository;
    private final UserRepository userRepository;
    private final MpesaClient mpesaClient;
    private final AuditService auditService;

    @Transactional
    public StkPushResponse initiateStkPush(StkPushRequest request, User user) {
        log.info("Initiating STK Push for order: {}", request.getOrderId());

        // Check for idempotency
        if (request.getIdempotencyKey() != null) {
            MpesaTransaction existing = transactionRepository
                    .findByIdempotencyKey(request.getIdempotencyKey())
                    .orElse(null);

            if (existing != null) {
                log.info("Duplicate request detected with idempotency key: {}", request.getIdempotencyKey());
                return buildResponse(existing);
            }
        }

        // Validate order
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == Order.OrderStatus.PAID) {
            throw new RuntimeException("Order already paid");
        }

        // Determine phone number
        String phone = determinePhone(request, user);

        // Validate amount
        if (request.getAmount().compareTo(order.getAmount()) != 0) {
            throw new RuntimeException("Amount mismatch");
        }

        // Create transaction record
        MpesaTransaction transaction = MpesaTransaction.builder()
                .txnId(UUID.randomUUID().toString())
                .order(order)
                .amount(request.getAmount())
                .currency("KES")
                .phone(phone)
                .initiatedBy(user)
                .initiationMethod(request.getSavedNumberId() != null ? "saved_number" : "manual")
                .status(MpesaTransaction.TransactionStatus.CREATED)
                .idempotencyKey(request.getIdempotencyKey())
                .requestTimestamp(LocalDateTime.now())
                .retryCount(0)
                .build();

        if (request.getSavedNumberId() != null) {
            SavedNumber savedNumber = savedNumberRepository.findById(request.getSavedNumberId())
                    .orElseThrow(() -> new RuntimeException("Saved number not found"));
            transaction.setSavedNumber(savedNumber);
        }

        transaction = transactionRepository.save(transaction);

        // Call M-Pesa
        try {
            MpesaStkPushResponse mpesaResponse = mpesaClient.initiateStkPush(
                    phone,
                    request.getAmount().toString(),
                    order.getOrderNumber(),
                    "Payment for order " + order.getOrderNumber()
            );

            // Update transaction with M-Pesa response
            transaction.setMerchantRequestId(mpesaResponse.getMerchantRequestID());
            transaction.setCheckoutRequestId(mpesaResponse.getCheckoutRequestID());
            transaction.setStatus(MpesaTransaction.TransactionStatus.PENDING);
            transaction = transactionRepository.save(transaction);

            // Audit log
            auditService.log("MpesaTransaction", transaction.getId(), "INITIATE_STK", user);

            return StkPushResponse.builder()
                    .txnId(transaction.getTxnId())
                    .status("PENDING")
                    .message("STK Push sent successfully")
                    .merchantRequestId(mpesaResponse.getMerchantRequestID())
                    .checkoutRequestId(mpesaResponse.getCheckoutRequestID())
                    .build();

        } catch (Exception e) {
            log.error("Error calling M-Pesa API", e);
            transaction.setStatus(MpesaTransaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            transactionRepository.save(transaction);

            throw new RuntimeException("Failed to initiate payment: " + e.getMessage(), e);
        }
    }

    private String determinePhone(StkPushRequest request, User user) {
        if (request.getSavedNumberId() != null) {
            SavedNumber savedNumber = savedNumberRepository.findById(request.getSavedNumberId())
                    .orElseThrow(() -> new RuntimeException("Saved number not found"));

            if (!savedNumber.getIsVerified()) {
                throw new RuntimeException("Saved number not verified");
            }

            return savedNumber.getPhone();
        }

        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            return request.getPhone();
        }

        throw new RuntimeException("Phone number is required");
    }

    private StkPushResponse buildResponse(MpesaTransaction transaction) {
        return StkPushResponse.builder()
                .txnId(transaction.getTxnId())
                .status(transaction.getStatus().name())
                .message("Transaction exists")
                .merchantRequestId(transaction.getMerchantRequestId())
                .checkoutRequestId(transaction.getCheckoutRequestId())
                .build();
    }
}
